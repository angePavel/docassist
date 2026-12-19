package fr.docassist.analyse.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Validation;

import org.junit.jupiter.api.Test;

import fr.docassist.analyse.application.port.out.ExtracteurIaPort;
import fr.docassist.analyse.domain.exception.ExtractionInvalideException;
import fr.docassist.analyse.domain.model.FactureReparation;

/** Les ports sortants sont des interfaces fonctionnelles : une lambda suffit pour simuler le modèle. */
class AnalyseServiceTest {

	private static AnalyseService service(ExtracteurIaPort extracteurIa) {
		return new AnalyseService(texte -> null, extracteurIa, Validation.buildDefaultValidatorFactory().getValidator());
	}

	private static FactureReparation facture(String siret, BigDecimal ttc) {
		return new FactureReparation("Plomberie Martin & Fils", siret, "F-2026-118", LocalDate.of(2026, 11, 12),
				"SIN-2026-0042", new BigDecimal("850.00"), new BigDecimal("85.00"), ttc, List.of());
	}

	@Test
	void une_facture_au_bon_format_est_acceptee() {
		FactureReparation lue = facture("12345678900021", new BigDecimal("935.00"));

		assertThat(service(texte -> lue).extraire("FACTURE ...")).isEqualTo(lue);
	}

	@Test
	void une_facture_mal_lue_par_le_modele_est_rejetee() {
		FactureReparation malLue = facture("123 456", null);

		assertThatThrownBy(() -> service(texte -> malLue).extraire("FACTURE ..."))
				.isInstanceOf(ExtractionInvalideException.class)
				.satisfies(e -> assertThat(((ExtractionInvalideException) e).getErreurs())
						.anyMatch(erreur -> erreur.startsWith("siret"))
						.anyMatch(erreur -> erreur.startsWith("montantTtc")));
	}

}
