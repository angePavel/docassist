package fr.docassist.document.domain.event;

import java.util.UUID;

import fr.docassist.analyse.domain.model.TypeDocument;

/**
 * L'analyse d'un document est terminée : il attend la validation d'un gestionnaire.
 *
 * Personne ne l'écoute encore. C'est le point d'entrée du futur module "dossier"
 * (regrouper les pièces par sinistre, vérifier la complétude).
 */
public record AnalyseTerminee(UUID documentId, TypeDocument type, int nombreAnomalies) implements EvenementDocument {
}
