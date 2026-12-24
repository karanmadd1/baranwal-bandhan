package com.baranwalbandhan.metrimonial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DemoApplicationTests {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}
}
