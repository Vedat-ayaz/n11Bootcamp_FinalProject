# Vedat: bu Dockerfile backend/ root context'inden build edilir.
# docker compose build context: ./backend, dockerfile: discovery-server/Dockerfile
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /workspace
COPY pom.xml .
COPY common-lib/pom.xml common-lib/
COPY discovery-server/pom.xml discovery-server/
COPY config-server/pom.xml config-server/
COPY api-gateway/pom.xml api-gateway/
COPY auth-service/pom.xml auth-service/
COPY user-service/pom.xml user-service/
COPY product-service/pom.xml product-service/
COPY inventory-service/pom.xml inventory-service/
COPY cart-service/pom.xml cart-service/
COPY order-service/pom.xml order-service/
COPY payment-service/pom.xml payment-service/
COPY notification-service/pom.xml notification-service/
COPY ai-copilot-service/pom.xml ai-copilot-service/
RUN mvn -q -pl discovery-server -am dependency:go-offline -DskipTests || true
COPY common-lib/src common-lib/src
COPY discovery-server/src discovery-server/src
RUN mvn -q -pl discovery-server -am clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /workspace/discovery-server/target/vedat-discovery-server.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java","-jar","/app/app.jar"]
