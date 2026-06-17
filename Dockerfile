# 階段一：使用 Maven 環境進行編譯打包
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# 階段二：使用純淨的 Java 環境執行編譯好的檔案
FROM eclipse-temurin:17-jre
WORKDIR /app
# 自動抓取 target 資料夾下打包好的 jar 檔
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]