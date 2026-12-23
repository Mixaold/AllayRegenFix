plugins {
    id("dev.kikugie.loom-back-compat")
}

val modId = property("mod.id") as String
val modName = property("mod.name") as String
val modVersion = property("mod.version") as String

val fabricLoader = property("deps.fabric_loader") as String
val mcCompat: String = sc.properties["mod.mc_compat"]
val jarSuffix: String = sc.properties["mod.jar_suffix"]
val javaRelease = (sc.properties["mod.java_version"] as String).toInt()
val unobfuscated = sc.current.version.substringBefore(".").toInt() >= 26

version = "$modVersion+$jarSuffix"
group = property("mod.group") as String
base.archivesName.set(modId)

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    if (!unobfuscated) {
        mappings(loom.officialMojangMappings())
    }
    modImplementation("net.fabricmc:fabric-loader:$fabricLoader")
}

loom {
    mods {
        register(modId) {
            sourceSet(sourceSets["main"])
        }
    }
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaRelease)
    targetCompatibility = JavaVersion.toVersion(javaRelease)
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaRelease))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaRelease)
}

tasks.withType<ProcessResources>().configureEach {
    val minLoader = if (unobfuscated) "0.18.0" else "0.16.0"
    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to modVersion,
        "minecraft" to mcCompat,
        "java" to ">=$javaRelease",
        "loader" to minLoader,
        "compat_level" to if (javaRelease >= 25) "JAVA_25" else "JAVA_21"
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
    filesMatching("*.mixins.json") { expand(props) }
}

tasks.jar {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$modId" }
    }
}
