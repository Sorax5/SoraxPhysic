plugins {
    `java-library`
    `java-test-fixtures`
}

repositories {
    mavenCentral()
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

dependencies {
    compileOnly("org.joml:joml:1.10.8")

    testFixturesApi("org.joml:joml:1.10.8")
    testFixturesApi(platform("org.junit:junit-bom:6.1.3"))
    testFixturesApi("org.junit.jupiter:junit-jupiter")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
