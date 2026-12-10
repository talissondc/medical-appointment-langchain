package com.example.medicalappointment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MedicalAppointmentLangchainApplication {

	public static void main(String[] args) {
		SpringApplication.run(MedicalAppointmentLangchainApplication.class, args);
	}

}
