package fr.docassist.document.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import fr.docassist.analyse.domain.model.TypeDocument;

/**
 * Photographie de l'état d'un {@link Document}, sans comportement.
 *
 * Sert de passerelle avec l'extérieur : l'adaptateur de persistance l'utilise pour enregistrer
 * et reconstituer un document, la couche application pour construire ses vues.
 * Le domaine reste ainsi libre de toute annotation JPA.
 *
 * @param version jeton de concurrence (verrou optimiste), géré par la persistance
 */
public record EtatDocument(
		UUID id,
		Long version,
		String nomFichier,
		String texte,
		StatutDocument statut,
		TypeDocument type,
		Double confiance,
		String resume,
		String prestataire,
		String numeroFacture,
		String numeroSinistre,
		BigDecimal montantTtc,
		List<String> anomalies,
		String erreur,
		String commentaireValidation,
		Instant dateReception,
		Instant dateAnalyse,
		Instant dateValidation) {

	public EtatDocument {
		anomalies = anomalies == null ? List.of() : List.copyOf(anomalies);
	}

}
