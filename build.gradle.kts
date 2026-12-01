import io.papermc.paperweight.userdev.ReobfArtifactConfiguration
import xyz.jpenilla.resourcefactory.bukkit.BukkitPluginYaml

plugins {
    java
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
    id("xyz.jpenilla.run-paper") version "3.1.0"
    id("xyz.jpenilla.resource-factory-bukkit-convention") version "1.5.0"
    id("com.gradleup.shadow") version "9.6.1"
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://maven.enginehub.org/repo/")
}

dependencies {
    paperweight.paperDevBundle("1.21.11-R0.1-SNAPSHOT")
    // 7.4.2 is the last WorldEdit release built for Java 21; 7.4.3+ targets Java 25
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.4.2")

    implementation("dev.jorel:commandapi-paper-shade:12.1.0")
    implementation("cz.advel.jbullet:jbullet:20101010-1")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

// Paper runs Mojang-mapped since 1.20.5: ship the dev jar as is, no reobfuscation
paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.MOJANG_PRODUCTION

bukkitPluginYaml {
    main = "fr.phylisiumstudio.soraxPhysic.SoraxPhysic"
    apiVersion = "1.21.11"
    load = BukkitPluginYaml.PluginLoadOrder.STARTUP
    authors.add("SoraxDubbing")
}

tasks {
    compileJava {
        options.encoding = Charsets.UTF_8.name()
        options.compilerArgs.add("-parameters")
    }

    shadowJar {
        relocate("dev.jorel.commandapi", "fr.phylisiumstudio.commandapi")
        minimize()
    }

    assemble {
        dependsOn(shadowJar)
    }

    runServer {
        minecraftVersion("1.21.11")
        downloadPlugins {
            modrinth("worldedit", "7.4.2")
        }
    }
}
