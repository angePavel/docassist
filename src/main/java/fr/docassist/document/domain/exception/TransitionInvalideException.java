package fr.docassist.document.domain.exception;

/** L'action demandée n'est pas possible dans le statut actuel du document. */
public class TransitionInvalideException extends RuntimeException {

	public TransitionInvalideException(String message) {
		super(message);
	}

}
