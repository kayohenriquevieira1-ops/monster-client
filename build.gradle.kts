import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.monsterclient"
version = "0.2.0"

base {
    archivesName.set("MonsterClient")
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

repositories {
    mavenCentral()
    maven("https://repo.spongepowered.org/maven/")
}

configurations {
    create("shade")
}

loom {
    mixin {
        defaultRefmapName.set("mixins.monsterclient.refmap.json")
    }
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")

    implementation("org.spongepowered:mixin:0.8.5")
    add("shade", "org.spongepowered:mixin:0.8.5")

    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.named<ShadowJar>("shadowJar") {
    archiveClassifier.set("all-dev")
    configurations = listOf(project.configurations["shade"])
    mergeServiceFiles()

    manifest {
        attributes(
            "TweakClass" to "org.spongepowered.asm.launch.MixinTweaker",
            "MixinConfigs" to "mixins.monsterclient.json"
        )
    }
}

val remapJar by tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
    archiveClassifier.set("")
    input.set(tasks.shadowJar.get().archiveFile)
}

tasks.assemble.get().dependsOn(remapJar)
