package fr.docassist.analyse.adapter.out.llm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.client.ResourceAccessException;

import fr.docassist.analyse.domain.exception.ModeleIndisponibleException;
import fr.docassist.analyse.domain.model.Classification;
import fr.docassist.analyse.domain.model.TypeDocument;

/** Teste l'adaptateur sans vrai modèle : prompts envoyés, conversion JSON, traduction des erreurs. */
class SpringAiClassifieurAdapterTest {

	private static SpringAiClassifieurAdapter adaptateur(ChatModel modele) {
		return new SpringAiClassifieurAdapter(ChatClient.builder(modele),
				new ClassPathResource("prompts/classification.st"));
	}

	@Test
	void convertit_la_reponse_du_modele_en_record() {
		var modele = new FauxModele("""
				{"type": "FACTURE", "confiance": 0.93,
				 "resume": "Facture de plomberie pour une recherche de fuite.",
				 "justification": "Mention FACTURE, numéro de facture, montants TTC."}
				""");

		Classification classification = adaptateur(modele).classifier("FACTURE N° F-2026-118 ...");

		assertThat(classification.type()).isEqualTo(TypeDocument.FACTURE);
		assertThat(classification.confiance()).isEqualTo(0.93);
		assertThat(classification.resume()).contains("plomberie");
	}

	@Test
	void envoie_le_prompt_systeme_et_le_document() {
		var modele = new FauxModele("""
				{"type": "AUTRE", "confiance": 0.5, "resume": "-", "justification": "-"}
				""");

		adaptateur(modele).classifier("Bonjour, je vous écris au sujet de mon dossier.");

		assertThat(modele.dernierPrompt().getSystemMessage().getText()).contains("gestion des sinistres");
		assertThat(modele.dernierPrompt().getUserMessage().getText())
				.contains("je vous écris au sujet de mon dossier");
	}

	@Test
	void accepte_un_document_contenant_des_accolades() {
		var modele = new FauxModele("""
				{"type": "COURRIER_ASSURE", "confiance": 0.8, "resume": "-", "justification": "-"}
				""");

		assertThat(adaptateur(modele).classifier("Référence dossier {SIN-2026-0042}").type())
				.isEqualTo(TypeDocument.COURRIER_ASSURE);
	}

	@Test
	void traduit_un_modele_injoignable_en_exception_du_module() {
		ChatModel modeleInjoignable = prompt -> {
			throw new ResourceAccessException("Connection refused");
		};

		assertThatThrownBy(() -> adaptateur(modeleInjoignable).classifier("texte"))
				.isInstanceOf(ModeleIndisponibleException.class)
				.hasMessageContaining("Connection refused");
	}

}
