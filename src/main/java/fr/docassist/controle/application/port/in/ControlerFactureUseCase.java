package fr.docassist.controle.application.port.in;

import java.util.List;

import fr.docassist.analyse.domain.model.FactureReparation;

/** Cas d'usage : appliquer les règles métier à une facture et renvoyer les anomalies trouvées. */
@FunctionalInterface
public interface ControlerFactureUseCase {

	List<String> controler(FactureReparation facture);

}
