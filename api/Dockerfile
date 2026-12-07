FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

RUN mkdir -p /root/.m2 && printf '<settings><mirrors><mirror><id>aliyunmaven</id><name>Aliyun</name><url>https://maven.aliyun.com/repository/public</url><mirrorOf>*</mirrorOf></mirror></mirrors></settings>' > /root/.m2/settings.xml

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=builder /app/target/goflash-api-1.0.0.jar /app/app.jar

EXPOSE 3101
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
