package fr.docassist.controle.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import fr.docassist.analyse.domain.model.FactureReparation;

class ReglesFactureTest {

	private final ReglesFacture regles = new ReglesFacture();

	private static FactureReparation facture(String ht, String tva, String ttc, String numeroSinistre) {
		return new FactureReparation("Plomberie Martin & Fils", "12345678900021", "F-2026-118",
				LocalDate.of(2026, 11, 12), numeroSinistre,
				new BigDecimal(ht), new BigDecimal(tva), new BigDecimal(ttc), List.of());
	}

	@Test
	void facture_coherente_sans_anomalie() {
		assertThat(regles.verifier(facture("850.00", "85.00", "935.00", "SIN-2026-0042"))).isEmpty();
	}

	@Test
	void detecte_des_totaux_incoherents() {
		assertThat(regles.verifier(facture("850.00", "85.00", "985.00", "SIN-2026-0042")))
				.anyMatch(a -> a.startsWith("Totaux incohérents"));
	}

	@Test
	void detecte_un_taux_de_tva_inhabituel() {
		assertThat(regles.verifier(facture("1000.00", "150.00", "1150.00", "SIN-2026-0042")))
				.containsExactly("Taux de TVA inhabituel : 15.0 %");
	}

	@Test
	void signale_l_absence_de_reference_sinistre() {
		assertThat(regles.verifier(facture("850.00", "85.00", "935.00", null)))
				.containsExactly("Aucune référence de sinistre sur la facture");
	}

}
