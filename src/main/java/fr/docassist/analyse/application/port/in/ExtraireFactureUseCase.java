package fr.docassist.analyse.application.port.in;

import fr.docassist.analyse.domain.exception.ExtractionInvalideException;
import fr.docassist.analyse.domain.model.FactureReparation;

/**
 * Cas d'usage : extraire les données d'une facture de réparation.
 *
 * Contrat : renvoie une facture dont le FORMAT est valide, ou lève {@link ExtractionInvalideException}.
 */
@FunctionalInterface
public interface ExtraireFactureUseCase {

	FactureReparation extraire(String texte);

}
