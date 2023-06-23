From openjdk:17
COPY target/JsonHubApi-0.0.1-SNAPSHOT.jar JSONHub.jar
EntryPoint ["java", "-jar", "JSONHub.jar" ]
