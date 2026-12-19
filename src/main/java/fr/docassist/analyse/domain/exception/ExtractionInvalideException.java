package fr.docassist.analyse.domain.exception;

import java.util.List;

/** Le modèle a renvoyé des données qui ne respectent pas le format attendu. */
public class ExtractionInvalideException extends RuntimeException {

	private final List<String> erreurs;

	public ExtractionInvalideException(List<String> erreurs) {
		super("Données extraites invalides : " + String.join(", ", erreurs));
		this.erreurs = List.copyOf(erreurs);
	}

	public List<String> getErreurs() {
		return erreurs;
	}

}
