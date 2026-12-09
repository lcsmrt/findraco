# Built from the repository root: docker build -f account/api/Dockerfile .
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
# Dependencies resolve in their own layer, so a source-only change reuses it. The module's parent is the root pom.
COPY pom.xml ./
# Error Prone runs inside javac and needs the jdk.compiler exports in jvm.config.
COPY .mvn/jvm.config .mvn/
COPY account/api/pom.xml account/api/
RUN mvn -B -f account/api/pom.xml dependency:go-offline
COPY account/api/src account/api/src
RUN mvn -B -f account/api/pom.xml -DskipTests package

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/account/api/target/*.jar app.jar
EXPOSE 3000
ENTRYPOINT ["java", "-jar", "app.jar"]
