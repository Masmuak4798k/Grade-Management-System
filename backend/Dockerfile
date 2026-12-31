# 后端镜像：多阶段构建（Maven 编译 + JRE 21 运行）
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# 先用只含 pom.xml 的层预热依赖缓存，源码变更时不必重新下载依赖
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms256m -Xmx512m" \
    DB_HOST=mysql \
    DB_PORT=3306 \
    DB_NAME=grade_system \
    DB_USER=root \
    DB_PASSWORD=123456
COPY --from=build /build/target/grade-system.jar /app/grade-system.jar
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=5 \
    CMD curl -fsS http://localhost:8080/api/health || exit 1
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/grade-system.jar"]
