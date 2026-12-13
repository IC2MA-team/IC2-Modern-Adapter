import java.util.Properties

pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.kikugie.dev/releases")
        maven("https://maven.minecraftforge.net/")
        maven("https://repo.spongepowered.org/repository/maven-public/")
        maven("https://maven.neoforged.net/releases/")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.7.11"
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

val repositoryRoot = file("../..").canonicalFile
val registry = Properties().apply {
    repositoryRoot.resolve("build-config/targets.properties").inputStream().use { load(it) }
}
val selector = Properties().apply {
    file("targets.properties").inputStream().use { load(it) }
}
val generation = selector.getProperty("generation") ?: error("Missing generation")
fun targetProperty(key: String): String = registry.getProperty(key)?.trim()
    ?.takeIf { it.isNotEmpty() } ?: error("Missing target property: $key")
val targets = targetProperty("targets").split(',').map(String::trim).filter { target ->
    targetProperty("target.$target.build.generation") == generation
}
require(targets.isNotEmpty()) { "No targets for $generation" }

stonecutter {
    kotlinController = true
    create(rootProject) {
        for (target in targets) {
            val loader = targetProperty("target.$target.source.platform")
            version(target, targetProperty("target.$target.minecraft_version"))
                .buildscript("build.$loader.gradle")
        }
        vcsVersion = selector.getProperty("vcsTarget")
    }
}

rootProject.name = "IC2-Modern-Adapter-$generation"
