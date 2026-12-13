// Модуль «ВышМаркет» (ДЗ-4): три сервиса — gateway, orders, payments.
// Подключается в корневом settings.gradle.kts:
//     include("modules:fourth_homework:gateway")
//     include("modules:fourth_homework:orders")
//     include("modules:fourth_homework:payments")
// Репозиторий mavenCentral, group и плагин Spring Boot задаёт корневой
// build.gradle.kts. Здесь — настройка, общая для всех трёх сервисов;
// в build.gradle.kts сервиса остаётся только то, чем он отличается.

// Каталог с конфигурацией Checkstyle — в модуле fourth_homework, а не в сервисе.
val checkstyleDir = layout.projectDirectory.dir("config/checkstyle")

// Код, который работает только с настоящими PostgreSQL и RabbitMQ: его
// проверяет запуск через docker compose и коллекция Postman, а не модульные
// тесты. В отчёте JaCoCo он виден, но в пороге покрытия не учитывается.
val infrastructure = listOf(
    "app/**", "config/**",
    "adapter/out/jdbc/**", "adapter/out/rabbit/**",
    "adapter/in/rabbit/**", "adapter/in/scheduling/**",
)

subprojects {
    apply(plugin = "java")
    apply(plugin = "jacoco")
    apply(plugin = "checkstyle")

    version = "1.0-SNAPSHOT"

    dependencies {
        "compileOnly"("org.projectlombok:lombok:1.18.48")
        "annotationProcessor"("org.projectlombok:lombok:1.18.48")

        "testImplementation"(platform("org.junit:junit-bom:6.0.0"))
        "testImplementation"("org.junit.jupiter:junit-jupiter")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<JavaCompile>().configureEach {
        // Кириллица в строках и Javadoc не зависит от кодировки ОС.
        options.encoding = "UTF-8"
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        // Сообщения тестов на русском читаются в любой консоли.
        systemProperty("stdout.encoding", "UTF-8")
        finalizedBy(tasks.named("jacocoTestReport"))
    }

    extensions.configure<JacocoPluginExtension> {
        toolVersion = "0.8.15"
    }

    tasks.withType<JacocoReport>().configureEach {
        dependsOn(tasks.named("test"))
        reports {
            html.required = true
            xml.required = true
        }
    }

    val main = the<SourceSetContainer>()["main"]
    tasks.withType<JacocoCoverageVerification>().configureEach {
        classDirectories.setFrom(
            main.output.classesDirs.asFileTree.matching { exclude(infrastructure) }
        )
        violationRules {
            rule {
                limit {
                    counter = "LINE"
                    minimum = "0.60".toBigDecimal()
                }
            }
        }
    }

    tasks.named("check") {
        dependsOn(tasks.withType<JacocoCoverageVerification>())
    }

    // Конфигурация общая для всех сервисов.
    extensions.configure<CheckstyleExtension> {
        toolVersion = "14.1.0"
        configDirectory = checkstyleDir
        configFile = checkstyleDir.file("checkstyle.xml").asFile
        isShowViolations = true
        // Режим предупреждений: нарушения стиля печатаются, но сборку не
        // роняют. Для строгого режима: isIgnoreFailures = false и
        // maxWarnings = 0 (как в ДЗ-2).
        isIgnoreFailures = true
    }
}
