// =================================================================== IMPORTS
import java.util.Properties

// =================================================================== PLUGINS
plugins {
    // -- JAVA <FORCE>
    id("java-library")
    // -- SHADOW <FORCE>
    id("com.gradleup.shadow") version "9.6.1"
    // -- LUCKPERMS <ADD-ON>
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

repositories {
    mavenCentral()
    // -- LUCKPERMS <ADD-ON>
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // -- PAPER <FORCE>
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    // -- LUCKPERMS <ADD-ON>
    compileOnly("net.luckperms:api:5.5")
}

// =================================================================== JAVA VERSION
java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

// =================================================================== BUILD OPTIONS (gradle.properties)
// Read straight from the file, so the freshly incremented number is always up to date
val propsFile = layout.projectDirectory.file("gradle.properties").asFile
val buildProps = Properties().apply {
    propsFile.reader().use { load(it) }
}

// -- ONLY SHADOW <FEATURE>
val onlyShadow = buildProps.getProperty("onlyShadow", "false").toBoolean()

// -- BUILD NUMERATION <FEATURE>
val numerationEnabled = buildProps.getProperty("buildNumeration.enabled", "false").toBoolean()
val numerationIncrement = buildProps.getProperty("buildNumeration.increment", "false").toBoolean()
val buildNumber = buildProps.getProperty("buildNumeration.number", "1").trim().toIntOrNull() ?: 1

// Final version used in the file name, e.g. "1.0.0-Build-0001"
val fileVersion = if (numerationEnabled) {
    "${project.version}-Build-${buildNumber.toString().padStart(4, '0')}"
} else {
    project.version.toString()
}

// =================================================================== TASKS
tasks {

    // ------- JAR
    jar {
        archiveVersion = fileVersion
        // -- ONLY SHADOW: disable the normal jar
        if (onlyShadow) enabled = false
    }

    // ------- SHADOW JAR
    shadowJar {
        archiveVersion = fileVersion
        // -- ONLY SHADOW: remove the "-all" classifier
        if (onlyShadow) archiveClassifier = ""
    }

    // ------- BUILD
    build {
        dependsOn(shadowJar)

        // -- BUILD NUMERATION: increment number after a successful build
        if (numerationEnabled && numerationIncrement) {
            val file = propsFile
            val next = buildNumber + 1
            doLast {
                val text = file.readText()
                val regex = Regex("(?m)^buildNumeration\\.number\\s*=.*$")
                val line = "buildNumeration.number=$next"
                file.writeText(
                    if (regex.containsMatchIn(text)) text.replaceFirst(regex, line)
                    else text.trimEnd() + "\n" + line + "\n"
                )
            }
        }
    }

    // ------- SERVER
    runServer {
        minecraftVersion("26.3")
        jvmArgs("-Xms2G", "-Xmx2G", "-Dcom.mojang.eula.agree=true")
    }

    // ------- RESOURCES
    processResources {
        val props = mapOf("version" to version, "description" to project.description)
        filesMatching("paper-plugin.yml") {
            expand(props)
        }
    }
}