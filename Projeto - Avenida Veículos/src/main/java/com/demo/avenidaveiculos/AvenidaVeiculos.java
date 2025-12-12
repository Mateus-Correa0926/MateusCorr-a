package com.demo.avenidaveiculos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling 
public class AvenidaVeiculos {

	public static void main(String[] args) {
		SpringApplication.run(AvenidaVeiculos.class, args);
	}
}
