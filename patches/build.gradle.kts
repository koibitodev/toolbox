import groovy.json.JsonSlurper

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

}

// Keep the selected package in compiled bytecode, not an external runtime file.
val packageConfig = rootProject.layout.projectDirectory.file("config.json")
val generatedPackageSources = layout.buildDirectory.dir("generated/sources/minecraftPackage/kotlin")

val generateMinecraftPackage = tasks.register("generateMinecraftPackage") {
    inputs.file(packageConfig)
    outputs.dir(generatedPackageSources)

    doLast {
        val config = JsonSlurper().parse(packageConfig.asFile) as? Map<*, *>
            ?: throw GradleException("config.json must contain a JSON object")
        val mcPackage = config["mcpackage"] as? String
            ?: throw GradleException("config.json: mcpackage must be a string")
        require(Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+").matches(mcPackage)) {
            "config.json: mcpackage must be a valid Android application ID"
        }
        require(mcPackage != "io.mrarm.mctoolbox") {
            "config.json: mcpackage cannot be Toolbox's own package"
        }

        val output = generatedPackageSources.get().file("app/mctoolbox/pkg/GeneratedMinecraftPackage.kt").asFile
        output.parentFile.mkdirs()
        output.writeText("package app.mctoolbox.pkg\n\ninternal const val MC_PACKAGE = \"$mcPackage\"\n")
        logger.lifecycle("Minecraft target package: $mcPackage")
    }
}

tasks.named("compileKotlin") {
    dependsOn(generateMinecraftPackage)
}

kotlin {
    sourceSets.named("main") {
        kotlin.srcDir(generatedPackageSources)
    }
    compilerOptions {
        freeCompilerArgs = listOf("-Xcontext-parameters")
    }
}
