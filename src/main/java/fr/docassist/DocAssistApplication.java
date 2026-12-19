package fr.docassist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * DocAssist est un monolithe modulaire : chaque sous-package direct (analyse, controle, document, web)
 * est un module dont Spring Modulith vérifie les frontières (voir ArchitectureTest).
 */
@SpringBootApplication
@EnableAsync // les analyses de documents tournent en arrière-plan
public class DocAssistApplication {

	public static void main(String[] args) {
		SpringApplication.run(DocAssistApplication.class, args);
	}

}
