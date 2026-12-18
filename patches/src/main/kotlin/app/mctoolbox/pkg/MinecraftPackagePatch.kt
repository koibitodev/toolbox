package app.mctoolbox.pkg

import app.mctoolbox.patches.shared.Constants.COMPATIBILITY_MCTOOLBOX
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val ORIGINAL_MC_PACKAGE = "com.mojang.minecraftpe"

private data class PackageLookup(
    val owner: String,
    val name: String,
    val result: String,
    val parameters: List<String> = emptyList()
)

private val lookups = listOf(
    PackageLookup("Lio/mrarm/mctoolbox/MinecraftActivity;", "onCreate", "V", listOf("Landroid/os/Bundle;")),
    PackageLookup("Ljd0;", "<init>", "V", listOf("Landroid/content/Context;")),
    PackageLookup("Lh60;", "<init>", "V", listOf("Landroid/content/Context;")),
    PackageLookup("Lio/mrarm/mctoolbox/RelaunchActivity;", "onCreate", "V", listOf("Landroid/os/Bundle;")),
    PackageLookup("Lio/mrarm/mctoolbox/DiagnosticActivity;", "onCreate", "V", listOf("Landroid/os/Bundle;")),
    PackageLookup("Lio/mrarm/mctoolbox/ErrorActivity;", "s", "V", listOf("Ljava/lang/String;")),
    PackageLookup("Lcom/mojang/minecraftpe/HardwareInformation;", "getInstallerPackageName", "Ljava/lang/String;"),
    PackageLookup("Lcom/mojang/minecraftpe/HardwareInformation;", "getSignaturesHashCode", "I")
)

@Suppress("unused")
val minecraftPackagePatch = bytecodePatch(
    name = "Custom Minecraft Package",
    description = "Loads Minecraft from the package configured in config.json when this bundle was built.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MCTOOLBOX)
    dependsOn(minecraftPackageResourcePatch)

    execute {
        // Resolve and validate every site before modifying any bytecode.
        // Do not touch Java class descriptors, Xbox client identities or Play Store links.
        val replacements = lookups.map { target ->
            val label = "${target.owner}->${target.name}"
            val clazz = mutableClassDefByOrNull(target.owner)
                ?: throw PatchException("Minecraft package lookup class missing: $label")
            val method = clazz.methods.singleOrNull {
                it.name == target.name &&
                    it.returnType == target.result &&
                    it.parameterTypes.map { type -> type.toString() } == target.parameters
            } ?: throw PatchException("Minecraft package lookup method missing or ambiguous: $label")
            val implementation = method.implementation
                ?: throw PatchException("Minecraft package lookup has no code: $label")
            val matches = implementation.instructions.withIndex().filter { (_, instruction) ->
                (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == ORIGINAL_MC_PACKAGE
            }
            if (matches.size != 1) {
                throw PatchException("Expected one Minecraft package literal in $label, found ${matches.size}")
            }
            val (index, instruction) = matches.single()
            val register = (instruction as OneRegisterInstruction).registerA
            Triple(method, index, register)
        }

        if (MC_PACKAGE != ORIGINAL_MC_PACKAGE) {
            replacements.forEach { (method, index, register) ->
                // Keep the original destination register; jumbo also handles large DEX string pools.
                method.replaceInstruction(index, "const-string/jumbo v$register, \"$MC_PACKAGE\"")
            }
        }
    }
}
