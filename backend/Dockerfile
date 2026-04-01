# 后端 Dockerfile - 多阶段构建
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app
COPY pom.xml .
# 先下载依赖，利用 Docker 缓存
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# 运行阶段
FROM tomcat:10.1-jdk17

# 删除默认应用
RUN rm -rf /usr/local/tomcat/webapps/*

# 复制构建产物
COPY --from=builder /app/target/expense-tracker.war /usr/local/tomcat/webapps/ROOT.war

# 创建上传目录
RUN mkdir -p /usr/local/tomcat/uploads
VOLUME /usr/local/tomcat/uploads

EXPOSE 8080

CMD ["catalina.sh", "run"]
