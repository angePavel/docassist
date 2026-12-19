package fr.docassist.document.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.docassist.document.domain.exception.DocumentIllisibleException;
import fr.docassist.document.domain.exception.DocumentIntrouvableException;
import fr.docassist.document.domain.exception.TransitionInvalideException;

/** Traduit les exceptions du module en réponses HTTP (RFC 9457), pour les contrôleurs de ce module uniquement. */
@RestControllerAdvice(assignableTypes = DocumentController.class)
class DocumentExceptionHandler {

	@ExceptionHandler(DocumentIntrouvableException.class)
	ProblemDetail documentIntrouvable(DocumentIntrouvableException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(TransitionInvalideException.class)
	ProblemDetail transitionInvalide(TransitionInvalideException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
	}

	@ExceptionHandler(DocumentIllisibleException.class)
	ProblemDetail documentIllisible(DocumentIllisibleException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), e.getMessage());
	}

}
