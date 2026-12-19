package fr.docassist.controle.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import fr.docassist.analyse.domain.model.FactureReparation;

/**
 * Service du domaine : les règles métier d'une facture de réparation.
 * Java pur, déterministe, sans framework : c'est ce qui rend les décisions explicables.
 */
public class ReglesFacture {

	private static final BigDecimal TOLERANCE = new BigDecimal("0.01");
	private static final BigDecimal TOLERANCE_TAUX = new BigDecimal("0.002");
	private static final List<BigDecimal> TAUX_TVA_FRANCE = List.of(
			new BigDecimal("0.20"), new BigDecimal("0.10"), new BigDecimal("0.055"), new BigDecimal("0.021"));

	public List<String> verifier(FactureReparation facture) {
		List<String> anomalies = new ArrayList<>();

		BigDecimal ht = facture.montantHt();
		BigDecimal tva = facture.montantTva();
		BigDecimal ttc = facture.montantTtc();

		if (ht.add(tva).subtract(ttc).abs().compareTo(TOLERANCE) > 0) {
			anomalies.add("Totaux incohérents : HT %s + TVA %s ≠ TTC %s".formatted(ht, tva, ttc));
		}

		if (ht.signum() > 0) {
			BigDecimal taux = tva.divide(ht, 4, RoundingMode.HALF_UP);
			boolean tauxConnu = TAUX_TVA_FRANCE.stream()
					.anyMatch(t -> t.subtract(taux).abs().compareTo(TOLERANCE_TAUX) <= 0);
			if (!tauxConnu) {
				anomalies.add("Taux de TVA inhabituel : %s %%".formatted(
						taux.movePointRight(2).setScale(1, RoundingMode.HALF_UP)));
			}
		}

		if (facture.numeroSinistre() == null || facture.numeroSinistre().isBlank()) {
			anomalies.add("Aucune référence de sinistre sur la facture");
		}

		// TODO (exercice phase 2) :
		// - facture en double (même prestataire + même numéro) : nécessite un port sortant vers la base
		// - montant supérieur au plafond de la garantie
		// - IBAN du prestataire différent de celui connu (signal de fraude)
		return anomalies;
	}

}
