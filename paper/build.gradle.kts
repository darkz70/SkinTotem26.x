plugins {
    java
}

group = "com.darkz.skintotem"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Paper 26.2 API. Provided by the server at runtime -> compileOnly.
    compileOnly("io.papermc.paper:paper-api:26.2.build.135-stable")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.processResources {
    val pluginVersion = version.toString()
    inputs.property("version", pluginVersion)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand("version" to pluginVersion)
    }
}

tasks.jar {
    archiveBaseName.set("VDS-Skin-Totem")
    archiveClassifier.set("paper")
    manifest {
        attributes(
            "Implementation-Title" to "[VDS]Skin Totem",
            "Implementation-Version" to version,
        )
    }
}
