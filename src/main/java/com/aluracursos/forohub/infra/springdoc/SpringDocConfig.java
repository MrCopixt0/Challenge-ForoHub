package com.aluracursos.forohub.infra.springdoc;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI customOpenAPI(){
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearer-key",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .info(new Info()
                        .title("ForoHub API - Proyecto Académico")
                        .description("API REST desarrollada con Spring Boot 3 para la gestión de tópicos, "
                                + "respuestas, cursos y usuarios. Incluye autenticación con JWT y operaciones CRUD.")
                        .contact(new Contact()
                                .name("Desarrollador de Tabernas")
                                .email("queesunemail@nose.com"))
                        .license(new License()
                                .name("Para uso academico y comercial xd")
                                .url("https://notenemos.com/licencia")));
    }
}