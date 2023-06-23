FROM openjdk:17
COPY target/JsonHubApi-0.0.1-SNAPSHOT.jar JSONHub.jar
ENTRYPOINT ["java", "-jar", "JSONHub.jar" ]
