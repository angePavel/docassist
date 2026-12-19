package fr.docassist.analyse.application.port.in;

import fr.docassist.analyse.domain.model.Classification;

/** Cas d'usage : identifier le type d'une pièce de sinistre. */
@FunctionalInterface
public interface ClassifierDocumentUseCase {

	Classification classifier(String texte);

}
