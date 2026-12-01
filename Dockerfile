# Etapa 1: compila o projeto com Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# Etapa 2: imagem leve só com o Java para executar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/karakara-*.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Xmx350m"
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
