# Этап 1 - сборка проекта в jar
FROM maven:3.9-amazoncorretto-21-debian AS maven
WORKDIR /url_shortcut
COPY . /url_shortcut
RUN mvn install

# Этап 2 - указание как запустить проект
FROM amazoncorretto:21
WORKDIR /url_shortcut
COPY --from=maven /url_shortcut/target/url_shortcut.jar url_shortcut.jar
CMD ["java", "-jar", "url_shortcut.jar"]