import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "com.wegielek"
version = "1.0.7"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// Configure IntelliJ Platform Gradle Plugin
// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    intellijPlatform {
//        create("IC", "2025.2.1")
        androidStudio("2026.2.3.6")
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)

        // Add necessary plugin dependencies for compilation here, example:
        bundledPlugin("com.intellij.java")
    }
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "251"
        }

        changeNotes = """
            <ul>
                <li><b>1.0.7</b> Minor improvements</li>
                <li><b>1.0.6</b> Improved error handling and eliminated stability issues</li>
                <li><b>1.0.5</b> Improve consistency between actions and UI</li>
                <li><b>1.0.4</b> Fix restart required bug</li>
                <li><b>1.0.3</b> Fix connection delay bug</li>
                <li><b>1.0.2</b> Initial version</li>
            </ul>
        """.trimIndent()
    }
    publishing {
        token.set(providers.environmentVariable("JB_MARKETPLACE_TOKEN"))
        // If you want to upload a new version of existing plugin:
        // channels.set(listOf("default"))
    }
}

tasks {
    // Set the JVM compatibility versions
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }
    patchPluginXml{
        version = "1.0.7"
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

kotlin {
    jvmToolchain(21)

    compilerOptions {
        jvmDefault.set(JvmDefaultMode.NO_COMPATIBILITY)
        jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
        )
    }
}
