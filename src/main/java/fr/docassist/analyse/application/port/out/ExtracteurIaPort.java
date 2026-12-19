package fr.docassist.analyse.application.port.out;

import fr.docassist.analyse.domain.model.FactureReparation;

/**
 * Port SORTANT : un modèle capable de lire une facture.
 * Il renvoie ce que le modèle a compris, sans garantie : la validation est faite par le service.
 */
@FunctionalInterface
public interface ExtracteurIaPort {

	FactureReparation extraire(String texte);

}
