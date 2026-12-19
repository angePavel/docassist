package fr.docassist.analyse.adapter.in.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.docassist.analyse.application.port.in.ClassifierDocumentUseCase;
import fr.docassist.analyse.application.port.in.ExtraireFactureUseCase;
import fr.docassist.analyse.domain.model.Classification;
import fr.docassist.analyse.domain.model.FactureReparation;

/**
 * Adaptateur entrant : bac à sable pour mettre au point les prompts.
 * Appels synchrones, rien n'est enregistré. Le vrai parcours passe par /api/documents.
 */
@RestController
@RequestMapping("/api/analyse")
class AnalyseController {

	private final ClassifierDocumentUseCase classifierDocument;
	private final ExtraireFactureUseCase extraireFacture;

	AnalyseController(ClassifierDocumentUseCase classifierDocument, ExtraireFactureUseCase extraireFacture) {
		this.classifierDocument = classifierDocument;
		this.extraireFacture = extraireFacture;
	}

	@PostMapping(path = "/classifier", consumes = MediaType.TEXT_PLAIN_VALUE)
	Classification classifier(@RequestBody String texte) {
		return classifierDocument.classifier(texte);
	}

	@PostMapping(path = "/extraire-facture", consumes = MediaType.TEXT_PLAIN_VALUE)
	FactureReparation extraireFacture(@RequestBody String texte) {
		return extraireFacture.extraire(texte);
	}

}
