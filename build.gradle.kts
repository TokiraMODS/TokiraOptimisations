plugins {
    java
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
}

group = "io.tokira"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://maven.fabricmc.net/")
    maven("https://repo.spongepowered.org/repository/maven-public/")
}

dependencies {
    // Pin the validated Paper build; floating builds can change NMS signatures.
    paperweight.paperDevBundle("26.3.build.278-stable")

    // Compile against the single-At API expected by MixinExtras 0.5.4.
    // MixinLoader's newer Fabric Mixin reads this representation at runtime.
    compileOnly("org.spongepowered:mixin:0.8.7")
    annotationProcessor("org.spongepowered:mixin:0.8.7")
    compileOnly("io.github.llamalad7:mixinextras-common:0.5.4")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.5.4")

    testRuntimeOnly("org.spongepowered:mixin:0.8.7")
    testRuntimeOnly("io.github.llamalad7:mixinextras-common:0.5.4")
}

paperweight.reobfArtifactConfiguration =
    io.papermc.paperweight.userdev.ReobfArtifactConfiguration.MOJANG_PRODUCTION

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    // Paper 26.3 requires Java 25. Fabric Mixin 0.17.4 supports JAVA_25 with
    // ASM 9.8, which is the version bundled by MixinLoader 2.1.0.
    options.release.set(25)
}

tasks.processResources {
    val properties = mapOf("version" to project.version.toString())
    filesMatching("plugin.yml") {
        expand(properties)
    }
}

tasks.jar {
    archiveFileName.set("tokira-optimizations-${project.version}.jar")
    manifest {
        attributes(
            "Implementation-Title" to "Tokira Optimizations",
            "Implementation-Version" to project.version,
            "Built-For-Minecraft" to "26.3",
            "Built-For-Paper-API" to "26.3",
            "paperweight-mappings-namespace" to "mojang"
        )
    }
}

val fastMapTest by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Runs the dependency-free fast-map regression tests."
    dependsOn("testClasses")
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("io.tokira.optimizations.fastmap.FastMapTest")
}

tasks.test {
    // FastMapTest is an executable regression suite, not a JUnit test class.
    failOnNoDiscoveredTests = false
}

tasks.check {
    dependsOn(fastMapTest)
}
