FROM maven:3.8-openjdk-11 AS build
WORKDIR /app
COPY pom.xml .
COPY pms-api/pom.xml pms-api/
COPY pms-knowledge/pom.xml pms-knowledge/
COPY pms-report/pom.xml pms-report/
RUN mvn dependency:go-offline -q
COPY . .
RUN mvn clean package -DskipTests -q

FROM openjdk:11-jre-slim
WORKDIR /app
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*
COPY --from=build /app/pms-api/target/*.jar app.jar
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --retries=3 CMD curl -f http://localhost:8080/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
