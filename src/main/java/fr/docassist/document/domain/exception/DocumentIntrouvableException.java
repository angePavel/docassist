package fr.docassist.document.domain.exception;

import java.util.UUID;

public class DocumentIntrouvableException extends RuntimeException {

	public DocumentIntrouvableException(UUID id) {
		super("Aucun document avec l'identifiant " + id);
	}

}
