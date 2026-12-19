package fr.docassist.document.domain.model;

public enum StatutDocument {
	/** Déposé, en attente d'analyse. */
	RECU,
	/** Analyse par le modèle en cours. */
	EN_ANALYSE,
	/** Analyse terminée : un gestionnaire doit vérifier et décider. */
	A_VALIDER,
	/** Erreur technique (modèle injoignable...) : peut être relancé. */
	ECHEC,
	/** Validé par un gestionnaire. */
	VALIDE,
	/** Rejeté par un gestionnaire. */
	REJETE
}
