# 1. 소스를 빌드한다. 결과물은 플랫폼과 무관한 jar이므로 빌드 머신의 플랫폼에서만 실행한다.
# buildx가 없는 기본 빌더는 BUILDPLATFORM을 채우지 않으므로 기본값을 linux(현재 머신)로 둔다.
FROM --platform=${BUILDPLATFORM:-linux} eclipse-temurin:25-jdk-noble AS build
WORKDIR /workspace

# 소스만 바뀌었을 때 Gradle과 의존성을 다시 받지 않도록 먼저 복사한다.
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN sh ./gradlew --no-daemon dependencies --configuration runtimeClasspath > /dev/null

COPY src src
RUN sh ./gradlew --no-daemon bootJar && cp build/libs/*.jar /app.jar

# 2. 실행 이미지를 만든다. 다른 플랫폼용 이미지도 에뮬레이션 없이 만들 수 있도록 RUN을 쓰지 않는다.
FROM eclipse-temurin:25-jre-noble
COPY --from=build /app.jar /app.jar

# 운영 DB 주소의 기본값. --env-file이나 compose의 MARIADB_URL이 우선한다.
ENV MARIADB_URL=jdbc:mariadb://ibooku.duckdns.org:3306/ibooku

# root 대신 권한이 없는 사용자로 실행한다.
USER 10001:10001

EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=Asia/Seoul", "-jar", "/app.jar"]
