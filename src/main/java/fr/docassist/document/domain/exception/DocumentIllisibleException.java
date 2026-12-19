package fr.docassist.document.domain.exception;

/** Le document ne contient pas de texte exploitable (texte vide, PDF scanné sans OCR...). */
public class DocumentIllisibleException extends RuntimeException {

	public DocumentIllisibleException(String message) {
		super(message);
	}

}
