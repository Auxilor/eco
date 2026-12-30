package wiki.ecohub.gradle

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File
import java.security.MessageDigest
import java.util.HexFormat

/**
 * Writes the SHA-256 of every built module jar to a file for the eco jar, one per line, so eco trusts
 * the modules it was built with without their hashes being on EcoHub.
 */
@CacheableTask
abstract class BuiltModulesTask : DefaultTask() {
    /** The shaded module jars. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val modules: ConfigurableFileCollection

    /** The file the hashes are written to, named as eco's BuiltModules reads it. */
    @get:OutputFile
    abstract val output: RegularFileProperty

    /**
     * Write the hash of every module jar.
     */
    @TaskAction
    fun write() {
        output.get().asFile.writeText(modules.files.map(::sha256).sorted().joinToString(separator = "\n", postfix = "\n"))
    }
}

/** The SHA-256 of this [file], as lowercase hex. */
internal fun sha256(file: File): String =
    HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(file.readBytes()))
