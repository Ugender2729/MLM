package com.example.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MultiLevelMarketApplication {

	public static void main(String[] args) {
		SpringApplication.run(MultiLevelMarketApplication.class, args);
		System.out.println("Multi-Level Market Application Started Successfully!");
	}

	@Bean
	CommandLineRunner printSwaggerUrl(@Value("${server.port:8080}") String serverPort,
	                                  @Value("${springdoc.swagger-ui.path:/swagger-ui/index.html}") String swaggerPath) {
		return args -> {
			String swaggerUrl = "http://localhost:" + serverPort + swaggerPath;
			System.out.println("---------------------------------------------------");
			System.out.println("Swagger UI available at: " + swaggerUrl);
			System.out.println("Health check available at: http://localhost:" + serverPort + "/health");
			System.out.println("---------------------------------------------------");
		};
	}
}

