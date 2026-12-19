package fr.docassist.analyse.domain.model;

/**
 * Les types de pièces qu'un gestionnaire sinistre reçoit.
 * Les valeurs sont décrites au modèle dans prompts/classification.st : gardez les deux synchronisés.
 */
public enum TypeDocument {
	DECLARATION_SINISTRE,
	CONSTAT_AMIABLE,
	DEVIS,
	FACTURE,
	RAPPORT_EXPERTISE,
	COURRIER_ASSURE,
	AUTRE
}
