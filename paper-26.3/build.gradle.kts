plugins {
    java
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
}

group = "org.mynion"
version = "1.7.0-paper26.3"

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
}

java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) }
sourceSets.main {
    java.srcDir("../common/src/main/java")
    resources.srcDir("../common/src/main/resources")
}
tasks.jar {
    archiveBaseName.set("Knockout-Paper")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}


tasks.processResources {
    inputs.property("pluginVersion", project.version.toString())
    filesMatching("plugin.yml") {
        filter { line -> line.replace("version: 1.6.1", "version: 1.7.0-paper26.3").replace("api-version: '1.19'", "api-version: '26.3'").replace("softdepend: [TAB, PlaceholderAPI, WorldGuard]", "softdepend: [TAB, PlaceholderAPI, WorldGuard, PvPManager]") }
    }
}


tasks.jar {
    from("../LICENSE") { into("META-INF") }
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
tasks.test { useJUnitPlatform() }
