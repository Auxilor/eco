#!/usr/bin/env bash
# Prints the version of the next dev build, such as 2027.02-dev.3. Run from the root of the repo.
#
# EcoHub gives the number, and N is one more than the highest already on Maven for it. Any answer that
# isn't clear fails, as a wrong version can't be taken back from Maven.
set -euo pipefail

next_version_url="${NEXT_VERSION_URL:-https://ecohub.wiki/api/public/versions/next}"
maven_url="${MAVEN_URL:-https://ecohub.wiki/maven}"

fail() {
  echo "::error::$1 Nothing was published." >&2
  exit 1
}

# Sets $status and $body. A missing or cut off answer has the status 000.
fetch() {
  local response
  if ! response="$(curl --silent --show-error --max-time 30 --write-out '\n%{http_code}' "$1")"; then
    status=000
    body=""
    return
  fi
  status="${response##*$'\n'}"
  body="${response%$'\n'*}"
}

# Sets $versions to the ones in an artifact's metadata, one per line, or nothing if it was never published.
fetch_versions() {
  local url="$maven_url/api/$1/maven-metadata.xml"
  fetch "$url"
  versions=""
  if [ "$status" = 404 ]; then
    return
  fi
  if [ "$status" != 200 ] || [[ "$body" != *"<metadata"*"</metadata>"* ]]; then
    fail "Could not read $url (HTTP $status)."
  fi
  versions="$(sed -nE 's|.*<version>([^<]+)</version>.*|\1|p' <<< "$body")"
}

# Raises $highest to the newest dev build of version $1 in $versions.
raise_highest() {
  local version build
  while read -r version; do
    build="${version#"$1"-dev.}"
    if [ "$build" != "$version" ] && [[ "$build" =~ ^[1-9][0-9]{0,8}$ ]] && [ "$build" -gt "$highest" ]; then
      highest="$build"
    fi
  done <<< "$versions"
}

fetch "$next_version_url"
if [ "$status" != 200 ]; then
  fail "EcoHub did not give the next version (HTTP $status)."
fi
number="$(jq -r '.version | strings' <<< "$body" 2> /dev/null || true)"
if [[ ! "$number" =~ ^20[0-9]{2}\.[0-9]{1,2}$ ]]; then
  fail "EcoHub's answer is not a version, such as 2027.02."
fi

# What this build uploads, as "<tree>/<folder> <version> <end of the file name>", for the check below.
uploads=(
  "api/wiki/ecohub/eco $number .jar"
  "api/wiki/ecohub/eco-bom $number .pom"
  "api/wiki/ecohub/eco-bom $number .module"
  "releases/wiki/ecohub/eco-plugin $number -all.jar"
)
highest=0
for artifact in eco eco-bom; do
  fetch_versions "wiki/ecohub/$artifact"
  raise_highest "$number"
done

# Modules that aren't released yet share the build's N, but keep their version until they are, which can
# be longer than a week. So their dev builds count as well, or an N could be used twice.
for properties in eco-modules/*/gradle.properties; do
  module="$(basename "$(dirname "$properties")")"
  version="$(sed -nE 's/^moduleVersion *= *([^[:space:]]+)[[:space:]]*$/\1/p' "$properties")"
  if [[ ! "$version" =~ ^[0-9]+(\.[0-9]+)*$ ]]; then
    fail "$properties has no valid moduleVersion."
  fi

  fetch_versions "wiki/ecohub/modules/$module"
  all_versions="$versions"
  fetch_versions "wiki/ecohub/modules/$module-module"
  if grep -qxF "$version" <<< "$all_versions" && grep -qxF "$version" <<< "$versions"; then
    continue
  fi

  versions="$all_versions"$'\n'"$versions"
  raise_highest "$version"
  uploads+=(
    "api/wiki/ecohub/modules/$module $version .jar"
    "api/wiki/ecohub/modules/$module-module $version .jar"
  )
done

# An upload that stopped halfway leaves files that aren't in the metadata, so skip numbers with any.
build=$((highest + 1))
while true; do
  if [ "$build" -gt $((highest + 100)) ]; then
    fail "No free dev build number found after $highest."
  fi

  requests=()
  for upload in "${uploads[@]}"; do
    read -r folder version ending <<< "$upload"
    requests+=(--output /dev/null "$maven_url/$folder/$version-dev.$build/${folder##*/}-$version-dev.$build$ending")
  done
  if ! statuses="$(curl --silent --show-error --max-time 60 --head --write-out '%{http_code}\n' "${requests[@]}")"; then
    fail "Could not check which files are on Maven."
  fi

  taken=false
  index=0
  while read -r status; do
    # Files in releases/ are private, so one that exists asks for a login.
    if [ "$status" = 200 ] || { [ "$status" = 401 ] && [[ "${uploads[$index]}" == releases/* ]]; }; then
      taken=true
    elif [ "$status" != 404 ]; then
      fail "Could not check if ${uploads[$index]%% *} is on Maven (HTTP $status)."
    fi
    index=$((index + 1))
  done <<< "$statuses"

  if [ "$taken" = false ]; then
    break
  fi
  build=$((build + 1))
done

echo "$number-dev.$build"
