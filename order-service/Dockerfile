FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY . .

RUN sh ./gradlew --no-daemon --max-workers=1 bootJar

RUN find build/libs -maxdepth 1 -name "*.jar" ! -name "*-plain.jar" -exec cp {} /app/app.jar \;

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/app.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
