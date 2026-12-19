package fr.docassist.document.application.port.in;

import java.util.List;
import java.util.UUID;

import fr.docassist.document.domain.model.StatutDocument;

/** Cas d'usage : consulter un document, ou les derniers documents (filtrés par statut si besoin). */
public interface ConsulterDocumentsUseCase {

	DocumentVue consulter(UUID id);

	/** @param statut filtre facultatif (null = tous) */
	List<DocumentVue> lister(StatutDocument statut);

}
