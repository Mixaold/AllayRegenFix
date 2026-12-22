pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.8"
    id("dev.kikugie.loom-back-compat") version "0.4.2"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // Obfuscated (remapping Loom):
        //   1.21.1  -> MC 1.21 - 1.21.4  (CompoundTag primitive getInt/getFloat, Entity.invulnerableTime)
        //   1.21.5  -> MC 1.21.5         (CompoundTag Optional getInt/getIntOr, Entity.invulnerableTime)
        //   1.21.8  -> MC 1.21.6 - 1.21.8 (ValueOutput/ValueInput, Entity.level() = method_37908)
        //   1.21.10 -> MC 1.21.9 - 1.21.11 (ValueOutput/ValueInput, Entity.level() renamed in 1.21.9)
        // Unobfuscated (non-remapping Loom):
        //   26.1.2  -> MC 26.1 - 26.2    (ValueOutput/ValueInput, Entity.invulnerableTime)
        //   26.3    -> MC 26.3           (ValueOutput/ValueInput, LivingEntity.damageCooldownTime)
        //   26.4    -> MC 26.4 - 26.4.1  (ValueOutput/ValueInput, LivingEntity.damageCooldownTime, healNaturally)
        versions("1.21.1", "1.21.5", "1.21.8", "1.21.10", "26.1.2", "26.3", "26.4")
        vcsVersion = "26.3"
    }
}

rootProject.name = "allayregenfix"
