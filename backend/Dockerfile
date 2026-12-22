# =============================================================
# 校园讲座/活动报名系统 - 后端镜像（SpringBoot 多阶段构建）
# 构建：docker build -t campus-activity-backend ./backend
# =============================================================

# ---------- 阶段 1：构建（Maven 打包） ----------
FROM maven:3.9-eclipse-temurin-23 AS builder
WORKDIR /build

# 先复制 pom.xml 单独拉取依赖，利用 Docker 层缓存
COPY pom.xml ./
RUN mvn -q dependency:go-offline

# 复制源码并打包（跳过测试）
COPY src ./src
RUN mvn -q clean package -DskipTests

# ---------- 阶段 2：运行（JRE） ----------
FROM eclipse-temurin:23-jre
WORKDIR /app

# 从构建阶段拷贝可执行 JAR
COPY --from=builder /build/target/activity-1.0.0.jar app.jar

# 上传文件持久化目录
VOLUME ["/app/upload"]

# 后端端口
EXPOSE 8080

# 数据库 / Redis / JWT 等配置均通过环境变量注入（application.yml 已支持）
ENTRYPOINT ["java", "-jar", "app.jar"]
