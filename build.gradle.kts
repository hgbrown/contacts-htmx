import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.kotlin.jpa)
}

group = "dev.hbrown"
version = libs.versions.project.get()

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get().toInt())
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
        jvmTarget.set(JvmTarget.JVM_25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Spring Boot
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.webmvc)

    // Kotlin
    implementation(libs.kotlin.reflect)
    implementation(libs.kotlin.stdlib)

    // Coroutines
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.reactor)

    // Jackson
    implementation(libs.jackson.module.kotlin)
    implementation(libs.jackson.dataformat.xml)
    implementation(libs.jackson.datatype.jsr310)

    // Error Handling
    implementation(libs.error.handling.starter)

    // JPearl
    implementation(libs.jpearl.core)

    // SQLite
    runtimeOnly(libs.sqlite.jdbc)
    implementation(libs.hibernate.community.dialects)

    // Kotlinx HTML
    implementation(libs.kotlinx.html.jvm)

    // Dev Tools
    developmentOnly(libs.spring.boot.devtools)

    // Test
    testImplementation(libs.bundles.test.starters.spring.boot)
    testImplementation(libs.bundles.test.mocking)
    testImplementation(libs.bundles.test.assertions)
    testImplementation(libs.bundles.test.coroutines)
    testImplementation(libs.bundles.test.rest.assured)

    testRuntimeOnly(libs.junit.platform.launcher)
}

springBoot {
    buildInfo()
}

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

tasks.getByName<Jar>("jar") {
    enabled = false
}

tasks.getByName<BootJar>("bootJar") {
    this.archiveFileName.set("${project.name}.jar")
}

tasks.withType<Test> {
    useJUnitPlatform()
    jvmArgs("-XX:+EnableDynamicAgentLoading", "-XX:+AllowRedefinitionToAddDeleteMethods")
}
