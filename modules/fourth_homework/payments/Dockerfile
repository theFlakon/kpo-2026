# Сборка: контекст — корень репозитория (там общий build.gradle.kts).
#   docker build -f modules/fourth_homework/payments/Dockerfile -t payments .
# Обычно собирается через docker compose (см. docker-compose.yml).

# --- 1. Сборка jar -----------------------------------------------------------
FROM gradle:9-jdk21 AS build
WORKDIR /home/gradle/repo

# Корневой файл со сборкой (репозиторий и версия Spring Boot) — как есть.
COPY build.gradle.kts .
# В образе нужен только один сервис, поэтому settings.gradle.kts свой.
RUN printf 'rootProject.name = "kpo-2026"\ninclude("modules:fourth_homework:payments")\n' \
    > settings.gradle.kts
COPY modules/fourth_homework modules/fourth_homework

RUN gradle --no-daemon -q :modules:fourth_homework:payments:bootJar

# --- 2. Запуск ---------------------------------------------------------------
FROM eclipse-temurin:21-jre
RUN useradd --system --no-create-home app
COPY --from=build /home/gradle/repo/modules/fourth_homework/payments/build/libs/app.jar /app.jar
USER app
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app.jar"]
