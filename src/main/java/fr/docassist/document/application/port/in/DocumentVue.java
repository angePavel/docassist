package fr.docassist.document.application.port.in;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import fr.docassist.analyse.domain.model.TypeDocument;
import fr.docassist.document.domain.model.Document;
import fr.docassist.document.domain.model.EtatDocument;
import fr.docassist.document.domain.model.StatutDocument;

/** Ce que les cas d'usage renvoient : une vue en lecture seule, sans le texte complet. */
public record DocumentVue(
		UUID id,
		String nomFichier,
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

	public static DocumentVue depuis(Document document) {
		EtatDocument e = document.etat();
		return new DocumentVue(e.id(), e.nomFichier(), e.statut(), e.type(), e.confiance(), e.resume(),
				e.prestataire(), e.numeroFacture(), e.numeroSinistre(), e.montantTtc(), e.anomalies(), e.erreur(),
				e.commentaireValidation(), e.dateReception(), e.dateAnalyse(), e.dateValidation());
	}

}
