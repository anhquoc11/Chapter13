# Stage 1: Build WAR with Maven & JDK 24
FROM maven:3.9-eclipse-temurin-24-noble AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run with Apache Tomcat 10.1 & JDK 24
FROM tomcat:10.1-jdk24-temurin-noble

# Remove default Tomcat webapps and deploy our WAR as ROOT.war
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

# Use Render's PORT env var if provided, otherwise default to 8080
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]
