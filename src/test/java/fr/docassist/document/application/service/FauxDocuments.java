package fr.docassist.document.application.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import fr.docassist.document.application.port.out.DocumentPersistancePort;
import fr.docassist.document.domain.model.Document;
import fr.docassist.document.domain.model.EtatDocument;
import fr.docassist.document.domain.model.StatutDocument;

/**
 * Faux adaptateur de persistance, en mémoire. C'est l'un des bénéfices de l'hexagonal :
 * le port étant notre propre interface, on l'implémente en quelques lignes, sans base ni Mockito.
 * Comme le vrai, il renvoie une NOUVELLE instance à chaque enregistrement, avec une version incrémentée.
 */
class FauxDocuments implements DocumentPersistancePort {

	private final Map<UUID, EtatDocument> stockage = new LinkedHashMap<>();

	@Override
	public Document enregistrer(Document document) {
		EtatDocument e = document.etat();
		long version = e.version() == null ? 0 : e.version() + 1;
		EtatDocument enregistre = new EtatDocument(e.id(), version, e.nomFichier(), e.texte(), e.statut(), e.type(),
				e.confiance(), e.resume(), e.prestataire(), e.numeroFacture(), e.numeroSinistre(), e.montantTtc(),
				e.anomalies(), e.erreur(), e.commentaireValidation(), e.dateReception(), e.dateAnalyse(),
				e.dateValidation());
		stockage.put(e.id(), enregistre);
		return Document.reconstituer(enregistre);
	}

	@Override
	public Optional<Document> charger(UUID id) {
		return Optional.ofNullable(stockage.get(id)).map(Document::reconstituer);
	}

	@Override
	public List<Document> listerRecents() {
		return trier(new ArrayList<>(stockage.values()));
	}

	@Override
	public List<Document> listerRecentsParStatut(StatutDocument statut) {
		return trier(stockage.values().stream().filter(e -> e.statut() == statut).toList());
	}

	private static List<Document> trier(List<EtatDocument> etats) {
		return etats.stream()
				.sorted(Comparator.comparing(EtatDocument::dateReception).reversed())
				.limit(50)
				.map(Document::reconstituer)
				.toList();
	}

	/** Raccourci pour les assertions des tests. */
	EtatDocument etat(UUID id) {
		return stockage.get(id);
	}

}
