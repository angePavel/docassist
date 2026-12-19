package fr.docassist.document.application.service;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import fr.docassist.analyse.application.port.in.ClassifierDocumentUseCase;
import fr.docassist.analyse.application.port.in.ExtraireFactureUseCase;
import fr.docassist.analyse.domain.exception.ExtractionInvalideException;
import fr.docassist.analyse.domain.model.Classification;
import fr.docassist.analyse.domain.model.FactureReparation;
import fr.docassist.analyse.domain.model.TypeDocument;
import fr.docassist.controle.application.port.in.ControlerFactureUseCase;
import fr.docassist.document.application.port.in.AnalyserDocumentUseCase;
import fr.docassist.document.application.port.out.DocumentPersistancePort;
import fr.docassist.document.application.port.out.EvenementsDocumentPort;
import fr.docassist.document.domain.event.AnalyseTerminee;
import fr.docassist.document.domain.exception.DocumentIntrouvableException;
import fr.docassist.document.domain.model.Document;
import fr.docassist.document.domain.model.StatutDocument;

/**
 * Implémente l'analyse d'un document, en s'appuyant sur les cas d'usage des modules analyse et controle.
 *
 * Point d'architecture : l'appel au modèle peut prendre plusieurs secondes. On ne le fait donc
 * PAS dans une transaction (elle bloquerait une connexion à la base pendant tout ce temps).
 * On enregistre le statut EN_ANALYSE, on appelle le modèle, puis on enregistre le résultat
 * dans une transaction courte.
 */
@Service
class AnalyseDocumentService implements AnalyserDocumentUseCase {

	private static final Logger log = LoggerFactory.getLogger(AnalyseDocumentService.class);

	private final DocumentPersistancePort documents;
	private final ClassifierDocumentUseCase classifierDocument;
	private final ExtraireFactureUseCase extraireFacture;
	private final ControlerFactureUseCase controlerFacture;
	private final EvenementsDocumentPort evenements;
	private final TransactionOperations transactions;

	AnalyseDocumentService(DocumentPersistancePort documents, ClassifierDocumentUseCase classifierDocument,
			ExtraireFactureUseCase extraireFacture, ControlerFactureUseCase controlerFacture,
			EvenementsDocumentPort evenements, TransactionOperations transactions) {
		this.documents = documents;
		this.classifierDocument = classifierDocument;
		this.extraireFacture = extraireFacture;
		this.controlerFacture = controlerFacture;
		this.evenements = evenements;
		this.transactions = transactions;
	}

	@Override
	public void analyser(UUID documentId) {
		Document document = documents.charger(documentId)
				.orElseThrow(() -> new DocumentIntrouvableException(documentId));

		if (!document.demarrerAnalyse()) {
			log.info("Document {} déjà analysé : événement rejoué, rien à faire", documentId);
			return;
		}
		document = documents.enregistrer(document); // le statut EN_ANALYSE est visible pendant l'appel au modèle

		try {
			Classification classification = classifierDocument.classifier(document.getTexte());
			document.enregistrerClassification(classification);
			if (classification.type() == TypeDocument.FACTURE) {
				extraireEtControler(document);
			}
			// TODO (exercice phase 2) : extraire aussi les DEVIS et les DECLARATION_SINISTRE
			document.terminerAnalyse();
		}
		catch (RuntimeException e) {
			log.error("Échec de l'analyse du document {} : {}", documentId, e.getMessage());
			document.echouer(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
		}

		Document resultat = document;
		transactions.executeWithoutResult(statut -> {
			documents.enregistrer(resultat);
			if (resultat.getStatut() == StatutDocument.A_VALIDER) {
				evenements.publier(new AnalyseTerminee(
						resultat.getId(), resultat.getType(), resultat.getAnomalies().size()));
			}
		});
	}

	private void extraireEtControler(Document document) {
		try {
			FactureReparation facture = extraireFacture.extraire(document.getTexte());
			document.enregistrerFacture(facture, controlerFacture.controler(facture));
		}
		catch (ExtractionInvalideException e) {
			// Pas une panne : le modèle a mal lu. Le gestionnaire vérifiera à la main.
			document.signalerExtractionInvalide(e.getErreurs());
		}
	}

}
