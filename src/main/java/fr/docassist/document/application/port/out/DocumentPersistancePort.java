package fr.docassist.document.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import fr.docassist.document.domain.model.Document;
import fr.docassist.document.domain.model.StatutDocument;

/** Port SORTANT : stocker et retrouver des documents. Implémenté en JPA, remplacé par un faux en test. */
public interface DocumentPersistancePort {

	/** @return le document tel qu'enregistré (avec sa nouvelle version) */
	Document enregistrer(Document document);

	Optional<Document> charger(UUID id);

	/** Les 50 derniers documents reçus. */
	List<Document> listerRecents();

	/** Les 50 derniers documents reçus ayant ce statut. */
	List<Document> listerRecentsParStatut(StatutDocument statut);

}
