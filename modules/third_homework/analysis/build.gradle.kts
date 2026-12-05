// Сервис File Analysis Service («Analysis»): проверка на сборку и отчёты.
// Общая настройка (Lombok, JUnit, JaCoCo, Checkstyle) — в build.gradle.kts
// модуля third_homework.

import org.springframework.boot.gradle.plugin.SpringBootPlugin
import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    java
    id("org.springframework.boot")
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
}

tasks.named<BootJar>("bootJar") {
    // Постоянное имя упрощает Dockerfile.
    archiveFileName = "app.jar"
}
