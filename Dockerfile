### Build
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

# Update dependencies
COPY pom.xml ./pom.xml
COPY .mvn ./.mvn
COPY --chmod=755 mvnw ./mvnw
RUN ./mvnw dependency:go-offline
# Compile
COPY src ./src
RUN ./mvnw -Dmaven.test.skip=true clean package

### Run
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar ./app.jar

CMD ["java", "-jar", "app.jar"]
