package de.uni_bremen.cs.swp.bokerfi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Hauptklasse der Spring Boot Anwendung.
 * Startet den Backend-Server.
 */
@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
public class BokerfiApplication {

	/**
	 * Einstiegspunkt der Anwendung.
	 *
	 * @param args Kommandozeilenargumente.
	 */
	public static void main(String[] args) {
		SpringApplication.run(BokerfiApplication.class, args);
	}
}
