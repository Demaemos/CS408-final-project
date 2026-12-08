package com.tylerandrews.lcg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// LAYER: back end | config | Starts the Spring Boot application.
/**
 * Starts and coordinates the Loose Cannon Games application.
 */
@SpringBootApplication
public class LcgApplication {

	public static void main(String[] args) {
		SpringApplication.run(LcgApplication.class, args);
	}

}
