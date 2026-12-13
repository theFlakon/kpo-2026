# Сборка: контекст — корень репозитория (там общий build.gradle.kts).
#   docker build -f modules/fourth_homework/gateway/Dockerfile -t gateway .
# Обычно собирается через docker compose (см. docker-compose.yml).

# --- 1. Сборка jar -----------------------------------------------------------
FROM gradle:9-jdk21 AS build
WORKDIR /home/gradle/repo

# Корневой файл со сборкой (репозиторий и версия Spring Boot) — как есть.
COPY build.gradle.kts .
# В образе нужен только один сервис, поэтому settings.gradle.kts свой.
RUN printf 'rootProject.name = "kpo-2026"\ninclude("modules:fourth_homework:gateway")\n' \
    > settings.gradle.kts
COPY modules/fourth_homework modules/fourth_homework

RUN gradle --no-daemon -q :modules:fourth_homework:gateway:bootJar

# --- 2. Запуск ---------------------------------------------------------------
FROM eclipse-temurin:21-jre
RUN useradd --system --no-create-home app
COPY --from=build /home/gradle/repo/modules/fourth_homework/gateway/build/libs/app.jar /app.jar

# Адреса сервисов внутри сети compose (переопределяются переменными окружения).
ENV ORDERS_URL=http://orders:8081 \
    PAYMENTS_URL=http://payments:8082
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
