#!/usr/bin/env bash
# Publishes the wiki.ecohub.eco-modules Gradle plugin, unless its version is already on Maven. Run from
# the root of the repo.
#
# Maven refuses to overwrite a released file, so a version that is only partly there fails.
set -euo pipefail

maven_url="${MAVEN_URL:-https://ecohub.wiki/maven}"

version="$(sed -nE 's/^version *= *([^[:space:]]+)[[:space:]]*$/\1/p' eco-gradle/gradle.properties)"
if [[ ! "$version" =~ ^[0-9]+(\.[0-9]+)*$ ]]; then
  echo "::error::eco-gradle/gradle.properties has no valid version." >&2
  exit 1
fi

plugin="$maven_url/api/wiki/ecohub/eco-gradle/$version/eco-gradle-$version"
marker_name="wiki.ecohub.eco-modules.gradle.plugin"
marker="$maven_url/api/wiki/ecohub/eco-modules/$marker_name/$version/$marker_name-$version"

present=0
missing=0
for file in "$plugin.jar" "$plugin.pom.md5" "$marker.pom.md5"; do
  status="$(curl --silent --show-error --max-time 30 --head --output /dev/null --write-out '%{http_code}' "$file" || true)"
  case "$status" in
    200) present=$((present + 1)) ;;
    404) missing=$((missing + 1)) ;;
    *)
      echo "::error::Could not check if $file is on Maven (HTTP $status)." >&2
      exit 1
      ;;
  esac
done

if [ "$missing" = 0 ]; then
  echo "eco-gradle $version is already published."
  exit 0
fi
if [ "$present" != 0 ]; then
  echo "::error::eco-gradle $version is only partly published. Raise its version, or remove it from the server." >&2
  exit 1
fi

./gradlew -p eco-gradle publish
