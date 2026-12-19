package fr.docassist.controle.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import fr.docassist.analyse.domain.model.FactureReparation;
import fr.docassist.controle.application.port.in.ControlerFactureUseCase;
import fr.docassist.controle.domain.service.ReglesFacture;

/** Implémente le cas d'usage en s'appuyant sur les règles du domaine. */
@Service
class ControleFactureService implements ControlerFactureUseCase {

	private final ReglesFacture regles = new ReglesFacture();

	@Override
	public List<String> controler(FactureReparation facture) {
		return regles.verifier(facture);
	}

}
