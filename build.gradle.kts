import org.jetbrains.changelog.Changelog
import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import java.util.*

// Build-time security pins: transitive deps of the Gradle plugins below (Dependabot alerts).
// Remove once the plugins ship fixed versions.
buildscript {
    dependencies {
        constraints {
            classpath("com.fasterxml.jackson.core:jackson-core:2.23.1")
            classpath("com.fasterxml.jackson.core:jackson-databind:2.23.1")
            classpath("org.jsoup:jsoup:1.24.1")
        }
    }
}

plugins {
    id("java")
    id("org.jetbrains.changelog") version "2.5.0"
    id("org.jetbrains.kotlin.jvm") version "2.4.21" // 2.5.x: wait for CodeQL support, see .github/dependabot.yml
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "eu.nahoj.xonsh"
version = providers.gradleProperty("pluginVersion").get()

// Load local.properties
val localProperties: Properties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { stream ->
        localProperties.load(stream)
    }
}

// Local IDE for development (runIde, compile). -PlocalIdePath=... takes precedence over local.properties.
val localIdePath: String? = providers.gradleProperty("localIdePath").orNull
    ?: localProperties.getProperty("localIdePath")

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // Set e.g. `localIdePath=/snap/pycharm-community/current` in `local.properties`.
        // Falls back to downloading the IDE from Maven if unset.
        if (localIdePath != null) {
            local(localIdePath)
        } else {
            pycharm("2026.3.0.2")
            jetbrainsRuntime()
        }
        plugin("com.redhat.devtools.lsp4ij", "0.30.1")
        bundledPlugin("org.jetbrains.plugins.textmate")
        pluginVerifier("1.411")
    }
}

// The project has no tests. The IntelliJ Platform Gradle Plugin still creates a `testUi` source set
// and adds IDE Starter to it (with dozens of transitive deps that Dependabot then flags). Drop them.
// Remove this block (and re-add a `testFramework(...)` dependency) when adding tests.
configurations.matching { it.name == "testUiImplementation" }.configureEach {
    withDependencies { clear() }
}

intellijPlatform {
    pluginVerification {
        ides {
            // Quick local check on a single IDE, instead of all recommended ones (as in CI):
            //   ./gradlew verifyPlugin -PverifyIde=local          # IDE at localIdePath (local.properties)
            //   ./gradlew verifyPlugin -PverifyIde=IU:2025.3.1    # downloaded; <product code>:<version>
            // Product codes: IC/IU (IntelliJ IDEA Community/Ultimate), PC/PY (PyCharm), ...
            // Can also be set as `verifyIde=...` in local.properties (-P takes precedence).
            val verifyIde = providers.gradleProperty("verifyIde").orNull
                ?: localProperties.getProperty("verifyIde")
            if (verifyIde == "local" && localIdePath != null) {
                local(localIdePath)
            } else if (verifyIde != null) {
                val (code, version) = verifyIde.split(":", limit = 2)
                create(IntelliJPlatformType.fromCode(code), version)
            } else {
                recommended()
            }
        }
    }
    pluginConfiguration {
        // "What's New" on the Marketplace: the CHANGELOG.md section of the current version
        // (created by patchChangelog in the Release workflow), or Unreleased before that.
        val changelog = project.changelog // local variable for configuration cache compatibility
        changeNotes = providers.gradleProperty("pluginVersion").map { pluginVersion ->
            with(changelog) {
                renderItem(
                    (getOrNull(pluginVersion) ?: getUnreleased())
                        .withHeader(false)
                        .withEmptySections(false),
                    Changelog.OutputType.HTML,
                )
            }
        }
        ideaVersion {
            sinceBuild = "242" // Java 21
            untilBuild = null
        }
    }
}

kotlin {
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
        vendor.set(JvmVendorSpec.JETBRAINS)
    }
}

val resolveGrammar = tasks.register<Exec>("resolveGrammar") {
    description = "Compile TextMate grammar JSON from vscode-xonsh's source YAML"
    group = "build"
    // TODO either make vscode-xonsh a proper submodule/dependency, or fork the grammar files
    onlyIf {
        file("../vscode-xonsh/src/tmlang").exists()
    }
    commandLine("python3", "scripts/resolve_grammar.py")
    inputs.dir("../vscode-xonsh/src/tmlang")
    inputs.file("scripts/resolve_grammar.py")
    outputs.file("src/main/resources/textmate/xonsh/syntaxes/xonsh.tmLanguage.json")
}

tasks.named("processResources") {
    dependsOn(resolveGrammar)
}
