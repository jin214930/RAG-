package com.example.rag;

import org.springframework.boot.SpringApplication;

public class TestRagApplication {
	static void main(String[] args) {
		SpringApplication.from(RagApplication::main).with(TestcontainersConfiguration.class).run(args);
	}
}
