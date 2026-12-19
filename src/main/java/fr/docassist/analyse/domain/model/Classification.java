package fr.docassist.analyse.domain.model;

/** Résultat de la classification d'un document. */
public record Classification(
		TypeDocument type,
		double confiance,
		String resume,
		String justification) {
}
