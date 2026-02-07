package com.example.carrental;

import org.springframework.boot.SpringApplication;

public class TestCarrentalApplication {

	public static void main(String[] args) {
		SpringApplication.from(CarrentalApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
