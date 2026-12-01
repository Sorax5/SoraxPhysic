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
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.4.2")

    implementation("dev.jorel:commandapi-paper-shade:12.1.0")
    implementation(project(":api"))
    runtimeOnly(project(":engine-bullet"))

    testImplementation(project(":engine-bullet"))
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

base {
    archivesName = "SoraxPhysic"
}

paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.MOJANG_PRODUCTION

bukkitPluginYaml {
    name = "SoraxPhysic"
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
        mergeServiceFiles()
        minimize {
            exclude(project(":engine-bullet"))
            exclude(dependency("cz.advel.jbullet:jbullet:.*"))
        }
    }

    assemble {
        dependsOn(shadowJar)
    }

    test {
        useJUnitPlatform()
    }

    runServer {
        minecraftVersion("1.21.11")
        downloadPlugins {
            modrinth("worldedit", "7.4.2")
        }
    }
}
