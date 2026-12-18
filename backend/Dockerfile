# ---- build stage ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# ---- run stage: a GraalVM JDK lets Truffle JIT-compile the guest languages ----
FROM ghcr.io/graalvm/jdk-community:21
WORKDIR /app
COPY --from=build /app/target/polyglotmesh-backend-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
