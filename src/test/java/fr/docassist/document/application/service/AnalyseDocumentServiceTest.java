package fr.docassist.document.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import fr.docassist.analyse.application.port.in.ClassifierDocumentUseCase;
import fr.docassist.analyse.application.port.in.ExtraireFactureUseCase;
import fr.docassist.analyse.domain.exception.ExtractionInvalideException;
import fr.docassist.analyse.domain.exception.ModeleIndisponibleException;
import fr.docassist.analyse.domain.model.Classification;
import fr.docassist.analyse.domain.model.FactureReparation;
import fr.docassist.analyse.domain.model.TypeDocument;
import fr.docassist.controle.domain.service.ReglesFacture;
import fr.docassist.document.domain.event.AnalyseTerminee;
import fr.docassist.document.domain.event.EvenementDocument;
import fr.docassist.document.domain.model.Document;
import fr.docassist.document.domain.model.EtatDocument;
import fr.docassist.document.domain.model.StatutDocument;

/** Aucun modèle, aucune base, aucun Docker : chaque port est remplacé par une lambda ou un faux en mémoire. */
class AnalyseDocumentServiceTest {

	private final FauxDocuments documents = new FauxDocuments();
	private final List<EvenementDocument> evenementsPublies = new ArrayList<>();
	private UUID documentId;

	@BeforeEach
	void deposer() {
		documentId = documents.enregistrer(Document.nouveau("piece.txt", "contenu du document")).getId();
	}

	private AnalyseDocumentService service(ClassifierDocumentUseCase classifier, ExtraireFactureUseCase extraire) {
		ReglesFacture regles = new ReglesFacture();
		return new AnalyseDocumentService(documents, classifier, extraire, regles::verifier, evenementsPublies::add,
				TransactionOperations.withoutTransaction());
	}

	private static Classification classeeComme(TypeDocument type) {
		return new Classification(type, 0.9, "résumé", "justification");
	}

	private static FactureReparation facture(String ttc) {
		return new FactureReparation("Plomberie Martin & Fils", "12345678900021", "F-2026-118",
				LocalDate.of(2026, 11, 12), "SIN-2026-0042",
				new BigDecimal("850.00"), new BigDecimal("85.00"), new BigDecimal(ttc), List.of());
	}

	@Test
	void une_facture_est_classee_extraite_controlee_puis_mise_a_valider() {
		service(texte -> classeeComme(TypeDocument.FACTURE), texte -> facture("985.00")).analyser(documentId);

		EtatDocument etat = documents.etat(documentId);
		assertThat(etat.statut()).isEqualTo(StatutDocument.A_VALIDER);
		assertThat(etat.montantTtc()).isEqualByComparingTo("985.00");
		assertThat(etat.anomalies()).singleElement().asString().startsWith("Totaux incohérents");
		assertThat(evenementsPublies).containsExactly(new AnalyseTerminee(documentId, TypeDocument.FACTURE, 1));
	}

	@Test
	void un_document_qui_n_est_pas_une_facture_n_est_pas_extrait() {
		ExtraireFactureUseCase interdit = texte -> {
			throw new AssertionError("l'extraction ne doit pas être appelée");
		};

		service(texte -> classeeComme(TypeDocument.COURRIER_ASSURE), interdit).analyser(documentId);

		assertThat(documents.etat(documentId).statut()).isEqualTo(StatutDocument.A_VALIDER);
		assertThat(documents.etat(documentId).type()).isEqualTo(TypeDocument.COURRIER_ASSURE);
	}

	@Test
	void une_extraction_invalide_devient_une_anomalie_a_verifier() {
		ExtraireFactureUseCase extractionQuiSeTrompe = texte -> {
			throw new ExtractionInvalideException(List.of("siret doit contenir exactement 14 chiffres"));
		};

		service(texte -> classeeComme(TypeDocument.FACTURE), extractionQuiSeTrompe).analyser(documentId);

		assertThat(documents.etat(documentId).statut()).isEqualTo(StatutDocument.A_VALIDER);
		assertThat(documents.etat(documentId).anomalies())
				.containsExactly("Extraction à vérifier manuellement : siret doit contenir exactement 14 chiffres");
	}

	@Test
	void un_modele_indisponible_met_le_document_en_echec() {
		ClassifierDocumentUseCase modeleInjoignable = texte -> {
			throw new ModeleIndisponibleException("Le modèle est injoignable", null);
		};

		service(modeleInjoignable, texte -> facture("935.00")).analyser(documentId);

		assertThat(documents.etat(documentId).statut()).isEqualTo(StatutDocument.ECHEC);
		assertThat(documents.etat(documentId).erreur()).isEqualTo("Le modèle est injoignable");
		assertThat(evenementsPublies).isEmpty();
	}

	@Test
	void un_evenement_rejoue_n_analyse_pas_deux_fois() {
		AtomicInteger appels = new AtomicInteger();
		var service = service(texte -> {
			appels.incrementAndGet();
			return classeeComme(TypeDocument.DEVIS);
		}, texte -> facture("935.00"));

		service.analyser(documentId);
		service.analyser(documentId);

		assertThat(appels).hasValue(1);
	}

}
