FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp clean package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/campus-kit.jar ./app.jar
RUN mkdir /app/uploads && chown 10001:10001 /app/uploads
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
