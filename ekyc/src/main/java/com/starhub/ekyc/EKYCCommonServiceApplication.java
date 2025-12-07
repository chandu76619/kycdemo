package com.starhub.ekyc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

@SpringBootApplication
@ServletComponentScan
public class EKYCCommonServiceApplication {
	

	public static void main(String[] args) {
		SpringApplication.run(EKYCCommonServiceApplication.class, args);
}
		
	}


