package fr.docassist.analyse.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.docassist.analyse.domain.exception.ExtractionInvalideException;
import fr.docassist.analyse.domain.exception.ModeleIndisponibleException;

/** Traduit les exceptions du module en réponses HTTP (RFC 9457), pour les contrôleurs de ce module uniquement. */
@RestControllerAdvice(assignableTypes = AnalyseController.class)
class AnalyseExceptionHandler {

	@ExceptionHandler(ExtractionInvalideException.class)
	ProblemDetail extractionInvalide(ExtractionInvalideException e) {
		ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422),
				"Le modèle a renvoyé des données invalides. Une vérification humaine est nécessaire.");
		probleme.setProperty("erreurs", e.getErreurs());
		return probleme;
	}

	@ExceptionHandler(ModeleIndisponibleException.class)
	ProblemDetail modeleIndisponible(ModeleIndisponibleException e) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
				"Le modèle d'IA est injoignable. En profil local, vérifiez qu'Ollama est lancé (ollama list).");
	}

}
