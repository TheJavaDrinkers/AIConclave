plugins {
    id("java")
    id("com.diffplug.spotless") version "6.23.3"
}

group = "org.conclave"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.openai:openai-java:1.6.1")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.test {
    useJUnitPlatform()
}

spotless {
    java {
        target(fileTree(".") {
            include("**/*.java")
            exclude("**/build/**", "**/build-*/**", "**/logs/**")
        })

        toggleOffOn()
        googleJavaFormat("1.19.1")
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()

        licenseHeader("")
    }
}

