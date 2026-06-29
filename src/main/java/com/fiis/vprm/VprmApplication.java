package com.fiis.vprm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // Habilita el cronómetro automático
public class VprmApplication {
	public static void main(String[] args) {
		SpringApplication.run(VprmApplication.class, args);
	}
}
