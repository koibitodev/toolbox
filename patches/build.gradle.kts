group = "koibitodev"

patches {
    about {
        name = "Toolbox Patches"
        description = "Morphe patches for Toolbox for Minecraft PE"
        source = "https://github.com/koibitodev/toolbox"
        author = "koibitodev"
        contact = "na"
        website = "https://github.com/koibitodev/toolbox"
        license = "GPLv3"
    }
}

dependencies {
    // Used by JsonGenerator.
    implementation(libs.gson)

    implementation(libs.morphe.patches.library)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn("buildAndroid")

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs = listOf("-Xcontext-parameters")
    }
}
