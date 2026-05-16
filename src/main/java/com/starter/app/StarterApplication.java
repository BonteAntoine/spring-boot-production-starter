package com.starter.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application.
 *
 * @SpringBootApplication = 3 annotations en une :
 *   - @Configuration        → cette classe peut déclarer des beans
 *   - @EnableAutoConfiguration → Spring Boot configure automatiquement
 *                               tout ce qu'il détecte (DataSource, Security...)
 *   - @ComponentScan        → scanne tout le package com.starter.app
 *                             pour trouver tes @Controller, @Service, @Repository
 */
@SpringBootApplication
public class StarterApplication {

    public static void main(String[] args) {
        SpringApplication.run(StarterApplication.class, args);
    }
}
