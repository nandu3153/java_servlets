
# ==========================================
# STAGE 1: Build the Java WAR using Maven
# ==========================================
FROM maven:3.10.2-eclipse-temurin-25 AS build

WORKDIR /app

# Copy Maven configuration and source code
COPY pom.xml .
COPY src ./src

# Build the WAR file
RUN mvn clean package -DskipTests


# ==========================================
# STAGE 2: Run the application using Tomcat
# ==========================================
FROM tomcat:11.0.29-jre25-temurin-noble

# Remove default Tomcat applications
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy generated WAR as ROOT.war
COPY --from=build /app/target/ServletPractice.war \
    /usr/local/tomcat/webapps/ROOT.war

# Copy startup script
COPY render-start.sh /usr/local/bin/render-start.sh

RUN chmod +x /usr/local/bin/render-start.sh

# Render's default HTTP port
EXPOSE 10000

# Start Tomcat
ENTRYPOINT ["/usr/local/bin/render-start.sh"]
