package fr.docassist.analyse.application.service;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.springframework.stereotype.Service;

import fr.docassist.analyse.application.port.in.ClassifierDocumentUseCase;
import fr.docassist.analyse.application.port.in.ExtraireFactureUseCase;
import fr.docassist.analyse.application.port.out.ClassifieurIaPort;
import fr.docassist.analyse.application.port.out.ExtracteurIaPort;
import fr.docassist.analyse.domain.exception.ExtractionInvalideException;
import fr.docassist.analyse.domain.model.Classification;
import fr.docassist.analyse.domain.model.FactureReparation;

/**
 * Implémente les cas d'usage de l'analyse.
 * Règle portée ici, quel que soit le modèle branché : on ne fait jamais confiance à la sortie d'un LLM
 * sans la valider.
 */
@Service
class AnalyseService implements ClassifierDocumentUseCase, ExtraireFactureUseCase {

	private final ClassifieurIaPort classifieurIa;
	private final ExtracteurIaPort extracteurIa;
	private final Validator validator;

	AnalyseService(ClassifieurIaPort classifieurIa, ExtracteurIaPort extracteurIa, Validator validator) {
		this.classifieurIa = classifieurIa;
		this.extracteurIa = extracteurIa;
		this.validator = validator;
	}

	@Override
	public Classification classifier(String texte) {
		return classifieurIa.classifier(texte);
	}

	@Override
	public FactureReparation extraire(String texte) {
		FactureReparation facture = extracteurIa.extraire(texte);

		Set<ConstraintViolation<FactureReparation>> violations = validator.validate(facture);
		if (!violations.isEmpty()) {
			throw new ExtractionInvalideException(violations.stream()
					.map(v -> v.getPropertyPath() + " " + v.getMessage())
					.sorted()
					.toList());
		}
		return facture;
	}

}
