import java.util.Properties
import org.gradle.api.tasks.Sync

plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.1-neoforge" /* [SC] DO NOT EDIT */

val repositoryRoot = rootProject.file("../..").canonicalFile
val registry = Properties().apply {
    repositoryRoot.resolve("build-config/targets.properties").inputStream().use { load(it) }
}
val common = Properties().apply {
    repositoryRoot.resolve("build-config/common.properties").inputStream().use { load(it) }
}
val selector = Properties().apply {
    rootProject.file("targets.properties").inputStream().use { load(it) }
}
val generation = selector.getProperty("generation")
val targets = registry.getProperty("targets").split(',').map(String::trim).filter {
    registry.getProperty("target.$it.build.generation") == generation
}
val archiveName = common.getProperty("common.mod.archive_name")
val modVersion = common.getProperty("common.mod.version")

// Collect only the production artifacts, after all target builds have completed.
// A single Sync task owns the family output directory (no parallel Copy races).
fun registerCollector(name: String, buildTask: String) = tasks.register<Sync>(name) {
    group = "build"
    description = "Run $buildTask for all $generation targets and collect release jars."
    dependsOn(targets.map { ":$it:$buildTask" })
    val artifacts = targets.map { target ->
        rootProject.file("versions/$target/build/libs/$archiveName-$modVersion+$target.jar")
    }
    from(artifacts)
    doFirst {
        artifacts.forEach { artifact ->
            check(artifact.isFile) { "Missing release artifact: $artifact" }
        }
    }
    into(rootProject.layout.buildDirectory.dir("libs"))
}

registerCollector("buildAndCollect", "build")
registerCollector("assembleAndCollect", "assemble")
