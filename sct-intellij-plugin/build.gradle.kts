import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.18.1"
}

group = "com.pinkmandarin"
version = "1.3.0"

val sctCoreVersion = project.property("sctCoreVersion") as String

repositories {
    mavenLocal()
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // IntelliJ IDEA Community (IC) is no longer published since 2025.3 (253);
        // the unified IntelliJ IDEA distribution replaces it.
        intellijIdea("2026.2")
        testFramework(TestFrameworkType.Platform)
    }

    implementation("com.pinkmandarin:sct-core:$sctCoreVersion")
    testImplementation("junit:junit:4.13.2")
}

java {
    // The 2026.2 platform ships Java 25 class files, so javac must run on JDK 25 to read them.
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

intellijPlatform {
    pluginConfiguration {
        id = "com.pinkmandarin.sct"
        name = "Spring Config Table"
        version = project.version.toString()
        description = """
            <p>Manage Spring Boot multi-environment YAML config files using a single Markdown table.</p>
            <ul>
                <li><b>Visual Table Editor</b> — Master-Detail layout with grouped property list, search filter, and inline editing for all environments</li>
                <li><b>YAML Lens</b> — View multiple YAML/Markdown files as a searchable property table with CSV export and precise source navigation</li>
                <li><b>YAML ↔ Markdown Migration</b> — Convert existing YAML files to master Markdown (with comments) and back</li>
                <li><b>Auto-Generation</b> — Automatically regenerates per-environment YAML files when the master Markdown changes</li>
                <li><b>Spring Metadata</b> — Type detection and auto-completion from spring-configuration-metadata.json</li>
                <li><b>Comment Round-Trip</b> — YAML inline comments preserved as HTML comments in Markdown</li>
                <li><b>Shareable Config</b> — Environment sort order in .sct-config.yml for team sharing via Git</li>
                <li><b>Multi-Module</b> — Configure different master files and output paths per module</li>
            </ul>
        """.trimIndent()
        vendor {
            name = "PinkMandarin"
            url = "https://github.com/pinkmandarin/spring-config-table"
        }
        ideaVersion {
            sinceBuild = "251"
            // No until-build: 243+ plugins stay compatible with future IDE releases.
            untilBuild = provider { null }
        }
    }

    pluginConfiguration {
        changeNotes = """
            <h3>1.3.0</h3>
            <ul>
                <li>Support IntelliJ IDEA 2026.2 (build 262), built against the unified IntelliJ IDEA distribution (Community is no longer published since 2025.3)</li>
                <li>until-build removed — the plugin stays installable on future IDE releases</li>
                <li>Minimum supported IDE raised to 2025.1 (build 251)</li>
                <li>Migrate action now uses the current FileSaverDescriptor API and filters for .md files</li>
                <li>Build toolchain: IntelliJ Platform Gradle Plugin 2.18.1, Gradle 9.6.1, JDK 25 compile with Java 21 byte code</li>
                <li>Added platform smoke tests (action registration, project services, notification group, table editor provider)</li>
            </ul>
            <h3>1.2.2</h3>
            <ul>
                <li>Support IntelliJ IDEA 2026.1 (build 261)</li>
                <li>Fix VFS refresh threading issue on 2026.1+ (wrap in WriteAction for EDT compatibility)</li>
                <li>Replace experimental WriteIntentReadAction with stable WriteAction API</li>
            </ul>
            <h3>1.2.0</h3>
            <ul>
                <li>Shareable config: .sct-config.yml in project root for Git-based team sharing of environment sort order (replaces embedded &lt;!-- sct-config --&gt;)</li>
                <li>Fix deprecated API usages (FileSaverDescriptor, Project.getBaseDir)</li>
            </ul>
            <h3>1.1.0</h3>
            <ul>
                <li>YAML Lens: precise double-click navigation using SnakeYAML Node API (fixes wrong line when duplicate key names exist)</li>
                <li>Migration: file save dialog now defaults to project root directory</li>
                <li>Settings: hint that embedded config in master file takes precedence over IDE settings</li>
            </ul>
            <h3>1.0.0</h3>
            <ul>
                <li>Initial release</li>
                <li>Master Markdown → per-environment YAML generation</li>
                <li>YAML → Markdown migration with comment preservation</li>
                <li>Visual table editor with Master-Detail layout and grouped property list</li>
                <li>YAML Lens viewer with search, filter, natural sort, CSV export</li>
                <li>Spring Boot metadata integration for type detection</li>
                <li>Configurable environment sorting (lifecycle × region)</li>
                <li>Auto-generation on file change with debounce</li>
                <li>Multi-module project support</li>
                <li>i18n: English + Korean</li>
            </ul>
        """.trimIndent()
    }

    pluginVerification {
        ides {
            // Oldest supported (since-build 251) and newest released platform.
            create(IntelliJPlatformType.IntellijIdeaCommunity, "2025.1")
            create(IntelliJPlatformType.IntellijIdea, "2026.2")
        }
    }

    signing {
        certificateChain.set(providers.environmentVariable("CERTIFICATE_CHAIN"))
        privateKey.set(providers.environmentVariable("PRIVATE_KEY"))
        password.set(providers.environmentVariable("PRIVATE_KEY_PASSWORD"))
    }

    publishing {
        token.set(providers.environmentVariable("PUBLISH_TOKEN"))
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    // Emit Java 21 byte code so the plugin also loads on 2024.3–2026.1 (JBR 21),
    // even though it is compiled against the 2026.2 platform.
    options.release = 21
}
