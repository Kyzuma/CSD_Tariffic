# Use Eclipse Temurin JDK 21 (official OpenJDK distribution)
FROM eclipse-temurin:21-jre-alpine

# Set working directory
WORKDIR /app

# Install curl for health checks
RUN apk add --no-cache curl

# Copy the pre-built JAR file
# Make sure to run 'mvn clean package -DskipTests' before building this image
COPY target/notification-service-0.0.1-SNAPSHOT.jar app.jar

# Expose port 8081
EXPOSE 8081

# Set Java options for container environment
ENV JAVA_OPTS="-Xmx256m -Xms128m"

# Run the JAR file
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
