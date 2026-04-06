FROM eclipse-temurin:8-jdk
WORKDIR /
ARG JAR_FILE=build/libs/AdoptRevenueManagement-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} AdoptRevenueManagement.jar
EXPOSE 40080
ENTRYPOINT ["java", "-jar", "/AdoptRevenueManagement.jar"]
