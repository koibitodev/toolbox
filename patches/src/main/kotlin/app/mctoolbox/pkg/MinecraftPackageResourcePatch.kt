package app.mctoolbox.pkg

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// Internal dependency; only Custom Minecraft Package is exposed in Morphe.
internal val minecraftPackageResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val queries = manifest.documentElement.getElementsByTagName("queries")
            if (queries.length != 1) {
                throw PatchException("Expected exactly one manifest <queries> element")
            }
            val query = queries.item(0) as Element
            val children = query.getElementsByTagName("package")
            val packages = (0 until children.length).map { children.item(it) as Element }
            val original = packages.singleOrNull {
                it.getAttribute("android:name") == ORIGINAL_MC_PACKAGE
            } ?: throw PatchException("Original Minecraft manifest package query missing or ambiguous")

            if (MC_PACKAGE != ORIGINAL_MC_PACKAGE) {
                if (packages.any { it.getAttribute("android:name") == MC_PACKAGE }) {
                    query.removeChild(original)
                } else {
                    original.setAttribute("android:name", MC_PACKAGE)
                }
            }
        }
    }
}
