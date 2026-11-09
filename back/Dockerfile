# ---------- Etapa 1: compila o projeto com Maven + JDK 17 ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Baixa as dependências primeiro (fica em cache enquanto o pom.xml não mudar)
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src
RUN mvn -q -B package -DskipTests

# ---------- Etapa 2: imagem final só com o JRE ----------
# Imagem multiplataforma (funciona em Intel/AMD e em ARM, como Macs com Apple Silicon)
FROM eclipse-temurin:17-jre
WORKDIR /app

# Roda sem privilégios de root
RUN groupadd --system app && useradd --system --gid app --no-create-home app
USER app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
