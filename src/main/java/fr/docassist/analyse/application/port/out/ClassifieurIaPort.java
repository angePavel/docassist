package fr.docassist.analyse.application.port.out;

import fr.docassist.analyse.domain.model.Classification;

/**
 * Port SORTANT : un modèle capable de classer un document.
 *
 * Implémentation actuelle : Spring AI (Ollama ou Claude selon le profil). On pourrait en brancher
 * d'autres sans toucher au service : règles simples, cascade petit modèle puis gros modèle...
 */
@FunctionalInterface
public interface ClassifieurIaPort {

	Classification classifier(String texte);

}
