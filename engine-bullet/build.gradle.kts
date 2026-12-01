plugins {
    `java-library`
}

repositories {
    mavenCentral()
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

dependencies {
    implementation(project(":api"))
    implementation("cz.advel.jbullet:jbullet:20101010-1")
    compileOnly("org.joml:joml:1.10.8")

    testImplementation(testFixtures(project(":api")))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
