package fr.docassist.document.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import fr.docassist.analyse.domain.model.Classification;
import fr.docassist.analyse.domain.model.FactureReparation;
import fr.docassist.analyse.domain.model.TypeDocument;
import fr.docassist.document.domain.exception.TransitionInvalideException;

/**
 * Une pièce de sinistre et son cycle de vie. Java pur : aucune annotation JPA ni Spring.
 *
 * Tous les changements de statut passent par des méthodes qui vérifient que la transition
 * est permise : impossible, par exemple, de valider un document qui n'a pas été analysé.
 */
public class Document {

	private final UUID id;
	private final Long version;
	private final String nomFichier;
	private final String texte;
	private final Instant dateReception;

	private StatutDocument statut;
	private TypeDocument type;
	private Double confiance;
	private String resume;
	private String prestataire;
	private String numeroFacture;
	private String numeroSinistre;
	private BigDecimal montantTtc;
	private final List<String> anomalies;
	private String erreur;
	private String commentaireValidation;
	private Instant dateAnalyse;
	private Instant dateValidation;

	// TODO (phase 5) : tracer le modèle utilisé et la version du prompt, pour l'audit des décisions

	private Document(EtatDocument e) {
		this.id = e.id();
		this.version = e.version();
		this.nomFichier = e.nomFichier();
		this.texte = e.texte();
		this.dateReception = e.dateReception();
		this.statut = e.statut();
		this.type = e.type();
		this.confiance = e.confiance();
		this.resume = e.resume();
		this.prestataire = e.prestataire();
		this.numeroFacture = e.numeroFacture();
		this.numeroSinistre = e.numeroSinistre();
		this.montantTtc = e.montantTtc();
		this.anomalies = new ArrayList<>(e.anomalies());
		this.erreur = e.erreur();
		this.commentaireValidation = e.commentaireValidation();
		this.dateAnalyse = e.dateAnalyse();
		this.dateValidation = e.dateValidation();
	}

	/** Un document qui vient d'être déposé. */
	public static Document nouveau(String nomFichier, String texte) {
		return new Document(new EtatDocument(UUID.randomUUID(), null, nomFichier, texte, StatutDocument.RECU,
				null, null, null, null, null, null, null, List.of(), null, null, Instant.now(), null, null));
	}

	/** Reconstitue un document existant (utilisé par la persistance). */
	public static Document reconstituer(EtatDocument etat) {
		return new Document(etat);
	}

	/** L'état courant, pour la persistance et les vues. */
	public EtatDocument etat() {
		return new EtatDocument(id, version, nomFichier, texte, statut, type, confiance, resume, prestataire,
				numeroFacture, numeroSinistre, montantTtc, anomalies, erreur, commentaireValidation, dateReception,
				dateAnalyse, dateValidation);
	}

	/**
	 * @return false si le document a déjà été analysé : l'événement a été rejoué
	 *         (par exemple après un redémarrage), il n'y a rien à refaire.
	 */
	public boolean demarrerAnalyse() {
		if (statut != StatutDocument.RECU && statut != StatutDocument.EN_ANALYSE) {
			return false;
		}
		statut = StatutDocument.EN_ANALYSE;
		erreur = null;
		return true;
	}

	public void enregistrerClassification(Classification classification) {
		verifierStatut(StatutDocument.EN_ANALYSE, "enregistrer une classification");
		type = classification.type();
		confiance = classification.confiance();
		resume = classification.resume();
	}

	public void enregistrerFacture(FactureReparation facture, List<String> anomaliesDetectees) {
		verifierStatut(StatutDocument.EN_ANALYSE, "enregistrer une facture");
		prestataire = facture.prestataire();
		numeroFacture = facture.numeroFacture();
		numeroSinistre = facture.numeroSinistre();
		montantTtc = facture.montantTtc();
		anomalies.addAll(anomaliesDetectees);
	}

	public void signalerExtractionInvalide(List<String> erreursDeValidation) {
		verifierStatut(StatutDocument.EN_ANALYSE, "signaler une extraction invalide");
		erreursDeValidation.forEach(e -> anomalies.add("Extraction à vérifier manuellement : " + e));
	}

	public void terminerAnalyse() {
		verifierStatut(StatutDocument.EN_ANALYSE, "terminer l'analyse");
		statut = StatutDocument.A_VALIDER;
		dateAnalyse = Instant.now();
	}

	public void echouer(String message) {
		statut = StatutDocument.ECHEC;
		erreur = message;
	}

	public void valider(DecisionValidation decision, String commentaire) {
		verifierStatut(StatutDocument.A_VALIDER, "valider ou rejeter");
		statut = decision == DecisionValidation.VALIDER ? StatutDocument.VALIDE : StatutDocument.REJETE;
		commentaireValidation = commentaire;
		dateValidation = Instant.now();
		// TODO (plus tard) : enregistrer QUI a validé, une fois l'authentification en place
	}

	public void relancer() {
		verifierStatut(StatutDocument.ECHEC, "relancer l'analyse");
		statut = StatutDocument.RECU;
		erreur = null;
		type = null;
		confiance = null;
		resume = null;
		prestataire = null;
		numeroFacture = null;
		numeroSinistre = null;
		montantTtc = null;
		anomalies.clear();
	}

	private void verifierStatut(StatutDocument attendu, String action) {
		if (statut != attendu) {
			throw new TransitionInvalideException(
					"Impossible de %s : le document est %s (attendu : %s)".formatted(action, statut, attendu));
		}
	}

	public UUID getId() {
		return id;
	}

	public String getTexte() {
		return texte;
	}

	public StatutDocument getStatut() {
		return statut;
	}

	public TypeDocument getType() {
		return type;
	}

	public List<String> getAnomalies() {
		return List.copyOf(anomalies);
	}

}
