package com.verificacion.api_ciudadana;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching; // 1. Importar

@SpringBootApplication
@EnableCaching // 2. Activar el caché en toda la aplicación
public class ApiCiudadanaApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiCiudadanaApplication.class, args);
	}

}

