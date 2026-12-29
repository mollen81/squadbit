FROM eclipse-temurin:21-jdk AS builder
WORKDIR /build

COPY gradlew .
COPY gradle ./gradle
COPY settings.gradle .
COPY build.gradle .

COPY proto-contracts/build.gradle ./proto-contracts/
COPY proto-contracts/src ./proto-contracts/src

COPY auth-service/build.gradle ./auth-service/
COPY auth-service/src ./auth-service/src

RUN ./gradlew :auth-service:clean :auth-service:build -x test --no-daemon

WORKDIR /build/auth-service/build/libs
RUN java -Djarmode=layertools -jar *[!plain].jar extract

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=builder /build/auth-service/build/libs/dependencies/ ./
COPY --from=builder /build/auth-service/build/libs/spring-boot-loader/ ./
COPY --from=builder /build/auth-service/build/libs/snapshot-dependencies/ ./
COPY --from=builder /build/auth-service/build/libs/application/ ./

EXPOSE 8089
EXPOSE 9099

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]