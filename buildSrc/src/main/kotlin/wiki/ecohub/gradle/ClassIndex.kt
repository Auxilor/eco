package wiki.ecohub.gradle

import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.zip.ZipFile

/**
 * Lazily reads class files out of a set of jars, keyed by internal name.
 *
 * Classes are parsed with ASM rather than loaded by a classloader so that the checker can run on
 * an older JVM than the one the classes were compiled for.
 */
internal class ClassIndex(jars: List<File>) : AutoCloseable {
    private val locations = HashMap<String, ZipFile>()
    private val cache = HashMap<String, ClassNode?>()
    private val open = ArrayList<ZipFile>()

    init {
        for (jar in jars) {
            if (!jar.isFile || !jar.name.endsWith(".jar")) {
                continue
            }

            val zip = ZipFile(jar)
            open += zip

            for (entry in zip.entries()) {
                if (entry.name.endsWith(".class")) {
                    locations.putIfAbsent(entry.name.removeSuffix(".class"), zip)
                }
            }
        }
    }

    /**
     * Find and parse a class, from the jars or from the running JVM for JDK classes.
     *
     * Results are cached, including misses.
     *
     * @param internalName The class's internal name.
     * @return The class, or null if it cannot be found.
     */
    fun find(internalName: String): ClassNode? {
        if (internalName in cache) {
            return cache[internalName]
        }

        val zip = locations[internalName]

        val node = try {
            val stream = if (zip != null) {
                zip.getInputStream(zip.getEntry("$internalName.class"))
            } else {
                jdkClass(internalName)
            }

            stream?.use { input ->
                ClassNode(Opcodes.ASM9).also {
                    ClassReader(input).accept(it, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
                }
            }
        } catch (_: IOException) {
            null
        }

        cache[internalName] = node
        return node
    }

    /**
     * JDK classes are not on the compile classpath, but every platform class hierarchy ends in one.
     * Without them the checker can never prove a member absent, so resolve them from the running JVM.
     */
    private fun jdkClass(internalName: String): InputStream? {
        if (JDK_PACKAGES.none { internalName.startsWith(it) }) {
            return null
        }

        return ClassLoader.getSystemResourceAsStream("$internalName.class")
    }

    /**
     * Check if a class is, or extends, another class.
     *
     * @param child The internal name of the class to check.
     * @param parent The internal name of the possible superclass.
     * @return If the parent is in the child's superclass chain.
     */
    fun isSubclassOf(child: String, parent: String): Boolean {
        var current: String? = child

        while (current != null) {
            if (current == parent) {
                return true
            }

            current = find(current)?.superName
        }

        return false
    }

    override fun close() {
        for (zip in open) {
            try {
                zip.close()
            } catch (_: IOException) {
                // Nothing to do.
            }
        }
    }

    private companion object {
        val JDK_PACKAGES = listOf("java/", "javax/", "jdk/", "sun/")
    }
}
