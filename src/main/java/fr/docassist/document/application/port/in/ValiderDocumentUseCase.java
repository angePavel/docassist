package fr.docassist.document.application.port.in;

import java.util.UUID;

import fr.docassist.document.domain.model.DecisionValidation;

/** Cas d'usage : la décision du gestionnaire sur un document analysé. */
@FunctionalInterface
public interface ValiderDocumentUseCase {

	DocumentVue valider(UUID id, DecisionValidation decision, String commentaire);

}
