FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre-alpine
RUN apk add --no-cache docker-cli && adduser -D -u 10001 app
COPY --from=build /src/target/arena-*.jar /app.jar
USER app
ENTRYPOINT ["java","-XX:MaxRAMPercentage=70","-jar","/app.jar"]
