FROM eclipse-temurin:21-jre
WORKDIR /opt
COPY target/*.jar /opt/app.jar
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]