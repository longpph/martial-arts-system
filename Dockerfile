# =============================================================================
# Multi-stage Dockerfile cho Lạc Việt Võ Đường (Spring Boot 3.5 + Java 21)
# Tối ưu image nhẹ & RAM 512 MB cho Render Free/Starter + Aiven MySQL 8
# Tài nguyên 3D (.glb) & ảnh upload được phục vụ từ Cloud Object Storage (R2/Supabase)
# =============================================================================

# --- Stage 1: Build executable JAR bằng Maven Wrapper ---
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /workspace

# Tận dụng Docker layer cache cho dependency Maven
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -B dependency:go-offline

# Copy mã nguồn (file .glb và uploads/ đã được loại bỏ qua .dockerignore)
COPY src/ src/
RUN ./mvnw -B package -DskipTests \
    && cp target/*.jar /workspace/app.jar

# --- Stage 2: Runtime siêu nhẹ với JRE 21 Alpine + non-root user ---
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# Cài đặt tzdata cho múi giờ Asia/Ho_Chi_Minh (khớp ADR-003)
RUN apk add --no-cache tzdata \
    && addgroup -S appgroup \
    && adduser -S appuser -G appgroup

COPY --from=builder --chown=appuser:appgroup /workspace/app.jar /app/app.jar

USER appuser

ENV TZ=Asia/Ho_Chi_Minh \
    SPRING_PROFILES_ACTIVE=prod \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+UseSerialGC -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
