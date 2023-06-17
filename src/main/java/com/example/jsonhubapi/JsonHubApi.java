package com.example.jsonhubapi;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableWebMvc
@SpringBootApplication
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer"
)
@OpenAPIDefinition(info = @Info(title = "JSONHub", version = "1.0", description = "JSONHub is a web-based application that provides developers with an easy and efficient way to create and manage dummy data or testing data for their projects" + "."))
@EnableScheduling
public class JsonHubApi {

    public static void main(String[] args) {
        SpringApplication.run(JsonHubApi.class, args);
    }

}
