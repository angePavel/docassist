package fr.docassist.analyse.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Données d'une facture de réparation (garage, plombier, artisan...).
 *
 * Les annotations Bean Validation (standard Jakarta, pas Spring) décrivent le FORMAT attendu.
 * Elles sont vérifiées par le service applicatif, car un LLM peut se tromper.
 */
public record FactureReparation(
		@NotBlank String prestataire,
		@Pattern(regexp = "\\d{14}", message = "doit contenir exactement 14 chiffres") String siret,
		@NotBlank String numeroFacture,
		@NotNull @PastOrPresent LocalDate dateFacture,
		String numeroSinistre,
		@NotNull @PositiveOrZero BigDecimal montantHt,
		@NotNull @PositiveOrZero BigDecimal montantTva,
		@NotNull @Positive BigDecimal montantTtc,
		List<LigneFacture> lignes) {

	public record LigneFacture(String designation, BigDecimal quantite, BigDecimal montantHt) {
	}

}
