package fr.docassist.document.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import fr.docassist.analyse.domain.model.Classification;
import fr.docassist.analyse.domain.model.TypeDocument;
import fr.docassist.document.domain.exception.TransitionInvalideException;

/** Le cycle de vie est protégé par le domaine lui-même : les transitions interdites échouent. */
class DocumentTest {

	private static Document documentAnalyse() {
		Document document = Document.nouveau("piece.txt", "texte");
		document.demarrerAnalyse();
		document.enregistrerClassification(new Classification(TypeDocument.DEVIS, 0.8, "résumé", "-"));
		document.terminerAnalyse();
		return document;
	}

	@Test
	void un_nouveau_document_est_recu() {
		Document document = Document.nouveau("piece.txt", "texte");

		assertThat(document.getStatut()).isEqualTo(StatutDocument.RECU);
		assertThat(document.etat().dateReception()).isNotNull();
		assertThat(document.etat().version()).isNull();
	}

	@Test
	void un_document_analyse_peut_etre_valide() {
		Document document = documentAnalyse();

		document.valider(DecisionValidation.VALIDER, "Conforme");

		assertThat(document.getStatut()).isEqualTo(StatutDocument.VALIDE);
		assertThat(document.etat().commentaireValidation()).isEqualTo("Conforme");
		assertThat(document.etat().dateValidation()).isNotNull();
	}

	@Test
	void on_ne_peut_pas_valider_un_document_pas_encore_analyse() {
		Document document = Document.nouveau("piece.txt", "texte");

		assertThatThrownBy(() -> document.valider(DecisionValidation.VALIDER, null))
				.isInstanceOf(TransitionInvalideException.class)
				.hasMessageContaining("RECU");
	}

	@Test
	void un_document_en_echec_peut_etre_relance() {
		Document document = Document.nouveau("piece.txt", "texte");
		document.demarrerAnalyse();
		document.echouer("Connection refused");

		document.relancer();

		assertThat(document.getStatut()).isEqualTo(StatutDocument.RECU);
		assertThat(document.etat().erreur()).isNull();
	}

	@Test
	void on_ne_peut_pas_relancer_un_document_valide() {
		Document document = documentAnalyse();
		document.valider(DecisionValidation.VALIDER, null);

		assertThatThrownBy(document::relancer).isInstanceOf(TransitionInvalideException.class);
	}

	@Test
	void l_etat_permet_de_reconstituer_le_meme_document() {
		Document original = documentAnalyse();

		Document reconstitue = Document.reconstituer(original.etat());

		assertThat(reconstitue.etat()).isEqualTo(original.etat());
	}

}
