package tn.esprim.GestionDesFoyer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class GestionDesFoyerApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestionDesFoyerApplication.class, args);
	}

}
