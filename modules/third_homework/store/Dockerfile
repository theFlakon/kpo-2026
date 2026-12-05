# Сборка: контекст — корень репозитория (там общий build.gradle.kts).
#   docker build -f modules/third_homework/store/Dockerfile -t store .
# Обычно собирается через docker compose (см. docker-compose.yml).

# --- 1. Сборка jar -----------------------------------------------------------
FROM gradle:9-jdk21 AS build
WORKDIR /home/gradle/repo

# Корневой файл со сборкой (репозиторий и версия Spring Boot) — как есть.
COPY build.gradle.kts .
# В образе нужен только один сервис, поэтому settings.gradle.kts свой.
RUN printf 'rootProject.name = "kpo-2026"\ninclude("modules:third_homework:store")\n' \
    > settings.gradle.kts
COPY modules/third_homework modules/third_homework

RUN gradle --no-daemon -q :modules:third_homework:store:bootJar

# --- 2. Запуск ---------------------------------------------------------------
FROM eclipse-temurin:21-jre
RUN useradd --system --no-create-home app
COPY --from=build /home/gradle/repo/modules/third_homework/store/build/libs/app.jar /app.jar

# Файлы хранятся в томе: переживают перезапуск контейнера.
ENV STORE_DIR=/data
RUN mkdir /data && chown app /data
VOLUME /data
USER app
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app.jar"]
