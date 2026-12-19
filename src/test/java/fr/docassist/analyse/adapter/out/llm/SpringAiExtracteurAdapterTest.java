package fr.docassist.analyse.adapter.out.llm;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ClassPathResource;

import fr.docassist.analyse.domain.model.FactureReparation;

class SpringAiExtracteurAdapterTest {

	@Test
	void convertit_la_reponse_du_modele_en_facture() {
		var modele = new FauxModele("""
				{"prestataire": "Plomberie Martin & Fils", "siret": "12345678900021",
				 "numeroFacture": "F-2026-118", "dateFacture": "2026-11-12",
				 "numeroSinistre": "SIN-2026-0042",
				 "montantHt": 850.00, "montantTva": 85.00, "montantTtc": 935.00,
				 "lignes": [{"designation": "Recherche de fuite", "quantite": 1, "montantHt": 180.00}]}
				""");
		var adaptateur = new SpringAiExtracteurAdapter(ChatClient.builder(modele),
				new ClassPathResource("prompts/extraction-facture.st"));

		FactureReparation facture = adaptateur.extraire("FACTURE ...");

		assertThat(facture.prestataire()).isEqualTo("Plomberie Martin & Fils");
		assertThat(facture.dateFacture()).isEqualTo(LocalDate.of(2026, 11, 12));
		assertThat(facture.montantTtc()).isEqualByComparingTo(new BigDecimal("935.00"));
		assertThat(facture.lignes()).hasSize(1);
		assertThat(modele.dernierPrompt().getSystemMessage().getText()).contains("extraire les informations");
	}

}
