package fr.docassist.document.application.port.out;

import fr.docassist.document.domain.event.EvenementDocument;

/**
 * Port SORTANT : publier un événement du domaine.
 * Appelé dans une transaction, l'événement n'est délivré qu'après le commit.
 */
@FunctionalInterface
public interface EvenementsDocumentPort {

	void publier(EvenementDocument evenement);

}
