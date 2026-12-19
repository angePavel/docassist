package fr.docassist.document.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import fr.docassist.analyse.domain.model.TypeDocument;
import fr.docassist.document.domain.model.EtatDocument;
import fr.docassist.document.domain.model.StatutDocument;

/**
 * Représentation JPA d'un document. Elle ne vit que dans l'adaptateur de persistance :
 * le domaine ne sait pas qu'elle existe. La conversion passe par {@link EtatDocument}.
 */
@Entity
@Table(name = "document")
class DocumentJpaEntity {

	@Id
	private UUID id;

	/** Verrou optimiste : empêche deux mises à jour concurrentes d'écraser l'une l'autre. */
	@Version
	private Long version;

	private String nomFichier;

	@Column(columnDefinition = "text")
	private String texte;

	@Enumerated(EnumType.STRING)
	private StatutDocument statut;

	@Enumerated(EnumType.STRING)
	private TypeDocument type;

	private Double confiance;

	@Column(length = 2000)
	private String resume;

	private String prestataire;

	private String numeroFacture;

	private String numeroSinistre;

	private BigDecimal montantTtc;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "document_anomalie", joinColumns = @JoinColumn(name = "document_id"))
	@OrderColumn(name = "position")
	@Column(name = "libelle", length = 1000)
	private List<String> anomalies = new ArrayList<>();

	@Column(length = 2000)
	private String erreur;

	@Column(length = 2000)
	private String commentaireValidation;

	private Instant dateReception;

	private Instant dateAnalyse;

	private Instant dateValidation;

	protected DocumentJpaEntity() {
		// requis par JPA
	}

	static DocumentJpaEntity depuis(EtatDocument e) {
		DocumentJpaEntity entite = new DocumentJpaEntity();
		entite.id = e.id();
		entite.version = e.version();
		entite.nomFichier = e.nomFichier();
		entite.texte = e.texte();
		entite.statut = e.statut();
		entite.type = e.type();
		entite.confiance = e.confiance();
		entite.resume = e.resume();
		entite.prestataire = e.prestataire();
		entite.numeroFacture = e.numeroFacture();
		entite.numeroSinistre = e.numeroSinistre();
		entite.montantTtc = e.montantTtc();
		entite.anomalies = new ArrayList<>(e.anomalies());
		entite.erreur = e.erreur();
		entite.commentaireValidation = e.commentaireValidation();
		entite.dateReception = e.dateReception();
		entite.dateAnalyse = e.dateAnalyse();
		entite.dateValidation = e.dateValidation();
		return entite;
	}

	EtatDocument versEtat() {
		return new EtatDocument(id, version, nomFichier, texte, statut, type, confiance, resume, prestataire,
				numeroFacture, numeroSinistre, montantTtc, anomalies, erreur, commentaireValidation, dateReception,
				dateAnalyse, dateValidation);
	}

}
