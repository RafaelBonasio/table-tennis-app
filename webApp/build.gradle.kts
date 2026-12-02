import com.codingfeline.buildkonfig.compiler.FieldSpec
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.buildkonfig)
    id("aboutlibraries-conventions")
}

val copyCoiServiceWorker = tasks.register<Copy>("copyCoiServiceWorker") {
    dependsOn(":kotlinWasmNpmInstall")

    from(rootProject.layout.buildDirectory.file("wasm/node_modules/coi-serviceworker/coi-serviceworker.min.js"))
    into(layout.buildDirectory.dir("copyCoiServiceWorker"))
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":sharedUI"))

            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui)

            implementation(libs.koin.core)

            implementation(npm("sqlite-worker", layout.projectDirectory.dir("sqlite-worker").asFile))
            implementation(npm("coi-serviceworker", "0.1.7"))
        }

        webMain {
            resources.srcDir(copyCoiServiceWorker.map { it.destinationDir })
        }
    }
}

val aboutLibrariesJsonPath = "files/aboutlibraries.json"

buildkonfig {
    packageName = "com.rafaelbonasio.tabletennisapp.web"
    exposeObjectWithName = "BuildKonfig"

    defaultConfigs {
        buildConfigField(FieldSpec.Type.STRING, "ABOUTLIBRARIES_JSON_PATH", aboutLibrariesJsonPath)
    }
}

val aboutLibrariesDirectory = layout.buildDirectory.dir("generated/aboutLibraries/webMain/composeResources")

compose.resources {
    packageOfResClass = "com.rafaelbonasio.tabletennisapp.web"

    customDirectory(
        sourceSetName = "commonMain",
        directoryProvider = tasks.named("exportLibraryDefinitions").map { aboutLibrariesDirectory.get() }
    )
}

aboutLibraries {
    collect {
        configPath = file("./aboutlibraries-config")
    }

    license {
        allowedLicensesMap = mapOf("MIT" to listOf("coi-serviceworker"))
    }

    export {
        outputFile = file(aboutLibrariesDirectory.map { it -> it.dir(aboutLibrariesJsonPath) })
    }
}