plugins {
    java
    id("com.gradleup.shadow") version "9.2.2"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
}

group = "org.mynion"
version = "1.7.0-paper26.3-storage.3"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/releases/")
    maven("https://maven.enginehub.org/repo/")
    maven("https://jitpack.io")
}

dependencies {
    paperweight.paperDevBundle("26.3.build.278-stable")
    compileOnly("com.github.NEZNAMY:TAB-API:5.0.3")
    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.14") { isTransitive = false }
    compileOnly("com.sk89q.worldguard:worldguard-core:7.0.14") { isTransitive = false }
    compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.3.9") { isTransitive = false }
    compileOnly("com.sk89q.worldedit:worldedit-core:7.3.9") { isTransitive = false }

    implementation("jline:jline:2.12.1")
    implementation("org.bstats:bstats-bukkit:3.0.2")
    implementation("org.xerial:sqlite-jdbc:3.49.1.0") { isTransitive = false }
}

java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) }
sourceSets.main {
    java.srcDir("../common/src/main/java")
    resources.srcDir("../common/src/main/resources")
}
tasks.jar { enabled = false }
tasks.shadowJar {
    archiveBaseName.set("Knockout-Paper")
    archiveClassifier.set("")
    relocate("org.bstats", "org.mynion.bstats")
    from("../LICENSE") { into("META-INF") }
}
tasks.assemble { dependsOn(tasks.shadowJar) }

tasks.processResources {
    inputs.property("pluginVersion", project.version.toString())
    filesMatching("plugin.yml") {
        filter { line -> line.replace("version: 1.6.1", "version: 1.7.0-paper26.3-storage.3").replace("api-version: '1.19'", "api-version: '26.3'").replace("softdepend: [TAB, PlaceholderAPI, WorldGuard]", "softdepend: [TAB, PlaceholderAPI, WorldGuard, PvPManager]") }
    }
}



dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testImplementation("io.papermc.paper:paper-api:26.3.build.278-stable")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
tasks.test { useJUnitPlatform() }
