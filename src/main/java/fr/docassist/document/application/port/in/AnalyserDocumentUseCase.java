package fr.docassist.document.application.port.in;

import java.util.UUID;

/** Cas d'usage : analyser un document reçu (classer, extraire si c'est une facture, contrôler). */
@FunctionalInterface
public interface AnalyserDocumentUseCase {

	void analyser(UUID documentId);

}
