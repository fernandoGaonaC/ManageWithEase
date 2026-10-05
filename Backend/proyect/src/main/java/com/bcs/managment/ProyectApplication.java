package com.bcs.managment;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.util.List;

@SpringBootApplication
public class ProyectApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProyectApplication.class, args);
	}

	@Bean
	public OpenAPI customOpenAPI() {
		// Al usar una ruta relativa "/", Swagger usará la URL del Codespace en lugar de localhost
		return new OpenAPI()
				.servers(List.of(new Server().url("/").description("Entorno GitHub Codespaces")));
	}
}
