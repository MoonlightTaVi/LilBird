### Build
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

COPY .mvn ./.mvn
COPY pom.xml .
COPY --chmod=755 mvnw .

COPY src ./src
RUN --mount=type=cache,target=/root/.m2/ ./mvnw -Dmaven.test.skip=true clean package

### Run
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar ./app.jar

CMD ["java", "-jar", "app.jar"]
