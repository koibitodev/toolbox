package app.mctoolbox.patches.installlocation

import app.morphe.patcher.Fingerprint

// Match the method identity, not its package literal, so the package patch can run in either order.
object McPackageLookupFingerprint : Fingerprint(
    definingClass = "Lio/mrarm/mctoolbox/MinecraftActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)
