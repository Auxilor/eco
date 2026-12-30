package wiki.ecohub.gradle

import org.objectweb.asm.Handle
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.InvokeDynamicInsnNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.TypeInsnNode

private val FIELD_HANDLE_TAGS = setOf(
    Opcodes.H_GETFIELD,
    Opcodes.H_GETSTATIC,
    Opcodes.H_PUTFIELD,
    Opcodes.H_PUTSTATIC
)

/**
 * Visit everything this class's code links against at runtime.
 *
 * Only instructions are read. Annotations are ignored, because the JVM tolerates a missing
 * annotation class, and compile-only ones are routinely left out of a shaded jar.
 */
internal inline fun ClassNode.forEachReference(
    onMember: (owner: String, name: String, desc: String, isMethod: Boolean) -> Unit,
    onType: (owner: String) -> Unit
) {
    for (method in methods) {
        for (insn in method.instructions) {
            when (insn) {
                is MethodInsnNode -> onMember(insn.owner, insn.name, insn.desc, true)
                is FieldInsnNode -> onMember(insn.owner, insn.name, insn.desc, false)
                is TypeInsnNode -> onType(insn.desc)
                is InvokeDynamicInsnNode -> for (argument in insn.bsmArgs) {
                    if (argument is Handle) {
                        onMember(argument.owner, argument.name, argument.desc, argument.tag !in FIELD_HANDLE_TAGS)
                    }
                }
            }
        }
    }
}

/**
 * Visit every method call and method reference with the kind of type the compiler saw as its owner.
 */
internal inline fun ClassNode.forEachCall(onCall: (owner: String, isInterface: Boolean) -> Unit) {
    for (method in methods) {
        for (insn in method.instructions) {
            when (insn) {
                is MethodInsnNode -> onCall(insn.owner, insn.itf)
                is InvokeDynamicInsnNode -> for (argument in insn.bsmArgs) {
                    if (argument is Handle && argument.tag !in FIELD_HANDLE_TAGS) {
                        onCall(argument.owner, argument.isInterface)
                    }
                }
            }
        }
    }
}
