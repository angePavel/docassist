package fr.docassist.document.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.docassist.analyse.domain.model.Classification;
import fr.docassist.analyse.domain.model.TypeDocument;
import fr.docassist.document.application.port.in.DocumentVue;
import fr.docassist.document.application.port.out.ExtractionTextePort;
import fr.docassist.document.domain.event.DocumentRecu;
import fr.docassist.document.domain.event.EvenementDocument;
import fr.docassist.document.domain.exception.DocumentIllisibleException;
import fr.docassist.document.domain.exception.DocumentIntrouvableException;
import fr.docassist.document.domain.exception.TransitionInvalideException;
import fr.docassist.document.domain.model.DecisionValidation;
import fr.docassist.document.domain.model.Document;
import fr.docassist.document.domain.model.StatutDocument;

class GestionDocumentsServiceTest {

	private final FauxDocuments documents = new FauxDocuments();
	private final List<EvenementDocument> evenementsPublies = new ArrayList<>();

	private GestionDocumentsService service(ExtractionTextePort extractionTexte) {
		return new GestionDocumentsService(documents, extractionTexte, evenementsPublies::add);
	}

	private GestionDocumentsService service() {
		return service(pdf -> "texte du PDF");
	}

	private UUID documentA_Valider() {
		Document document = Document.nouveau("devis.txt", "DEVIS ...");
		document.demarrerAnalyse();
		document.enregistrerClassification(new Classification(TypeDocument.DEVIS, 0.9, "Devis de garage", "-"));
		document.terminerAnalyse();
		return documents.enregistrer(document).getId();
	}

	@Test
	void deposer_un_texte_enregistre_le_document_et_demande_son_analyse() {
		DocumentVue vue = service().deposerTexte("facture.txt", "FACTURE ...");

		assertThat(vue.statut()).isEqualTo(StatutDocument.RECU);
		assertThat(documents.etat(vue.id())).isNotNull();
		assertThat(evenementsPublies).containsExactly(new DocumentRecu(vue.id()));
	}

	@Test
	void deposer_un_pdf_utilise_le_texte_extrait() {
		DocumentVue vue = service(pdf -> "FACTURE extraite du PDF").deposerPdf("facture.pdf", new byte[] { 1 });

		assertThat(documents.etat(vue.id()).texte()).isEqualTo("FACTURE extraite du PDF");
	}

	@Test
	void un_pdf_sans_texte_est_refuse() {
		assertThatThrownBy(() -> service(pdf -> "  ").deposerPdf("scan.pdf", new byte[] { 1 }))
				.isInstanceOf(DocumentIllisibleException.class)
				.hasMessageContaining("scan");
		assertThat(evenementsPublies).isEmpty();
	}

	@Test
	void un_texte_vide_est_refuse() {
		assertThatThrownBy(() -> service().deposerTexte("vide.txt", " "))
				.isInstanceOf(DocumentIllisibleException.class);
	}

	@Test
	void valider_un_document_analyse() {
		UUID id = documentA_Valider();

		DocumentVue vue = service().valider(id, DecisionValidation.REJETER, "Devis, pas une facture");

		assertThat(vue.statut()).isEqualTo(StatutDocument.REJETE);
		assertThat(documents.etat(id).commentaireValidation()).isEqualTo("Devis, pas une facture");
	}

	@Test
	void valider_deux_fois_est_refuse() {
		UUID id = documentA_Valider();
		service().valider(id, DecisionValidation.VALIDER, null);

		assertThatThrownBy(() -> service().valider(id, DecisionValidation.VALIDER, null))
				.isInstanceOf(TransitionInvalideException.class);
	}

	@Test
	void relancer_un_document_en_echec_redemande_son_analyse() {
		Document document = Document.nouveau("piece.txt", "texte");
		document.demarrerAnalyse();
		document.echouer("Connection refused");
		UUID id = documents.enregistrer(document).getId();

		DocumentVue vue = service().relancer(id);

		assertThat(vue.statut()).isEqualTo(StatutDocument.RECU);
		assertThat(evenementsPublies).containsExactly(new DocumentRecu(id));
	}

	@Test
	void consulter_un_document_inexistant() {
		assertThatThrownBy(() -> service().consulter(UUID.randomUUID()))
				.isInstanceOf(DocumentIntrouvableException.class);
	}

	@Test
	void lister_par_statut() {
		documentA_Valider();
		service().deposerTexte("autre.txt", "texte");

		assertThat(service().lister(StatutDocument.A_VALIDER)).hasSize(1);
		assertThat(service().lister(null)).hasSize(2);
	}

}
