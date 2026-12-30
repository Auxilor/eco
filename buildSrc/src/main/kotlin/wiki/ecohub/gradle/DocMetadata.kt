package wiki.ecohub.gradle

import org.gradle.api.file.FileCollection
import org.gradle.api.tasks.ClasspathNormalizer
import org.gradle.api.tasks.bundling.Jar

/**
 * Strips the wiki-only metadata from this jar once it is built. See [DocMetadataStripper].
 *
 * @param classpath What the jar's classes compile against, for superclasses outside the jar.
 */
fun Jar.stripDocMetadata(classpath: FileCollection) {
    inputs.files(classpath).withPropertyName("docMetadataClasspath").withNormalizer(ClasspathNormalizer::class.java)

    doLast {
        DocMetadataStripper(classpath.files).strip(archiveFile.get().asFile, logger)
    }
}
