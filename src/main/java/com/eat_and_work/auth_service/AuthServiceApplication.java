package com.eat_and_work.auth_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@org.springframework.data.jpa.repository.config.EnableJpaRepositories(basePackages = "com.eat_and_work.auth_service.repository")
@org.springframework.boot.autoconfigure.domain.EntityScan(basePackages = "com.eat_and_work.auth_service.enitity")
@org.springframework.context.annotation.ComponentScan(basePackages = "com.eat_and_work.auth_service")
public class AuthServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
	}

}
