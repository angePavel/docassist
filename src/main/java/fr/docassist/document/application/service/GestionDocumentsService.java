package fr.docassist.document.application.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.docassist.document.application.port.in.ConsulterDocumentsUseCase;
import fr.docassist.document.application.port.in.DeposerDocumentUseCase;
import fr.docassist.document.application.port.in.DocumentVue;
import fr.docassist.document.application.port.in.RelancerAnalyseUseCase;
import fr.docassist.document.application.port.in.ValiderDocumentUseCase;
import fr.docassist.document.application.port.out.DocumentPersistancePort;
import fr.docassist.document.application.port.out.EvenementsDocumentPort;
import fr.docassist.document.application.port.out.ExtractionTextePort;
import fr.docassist.document.domain.event.DocumentRecu;
import fr.docassist.document.domain.exception.DocumentIllisibleException;
import fr.docassist.document.domain.exception.DocumentIntrouvableException;
import fr.docassist.document.domain.model.DecisionValidation;
import fr.docassist.document.domain.model.Document;
import fr.docassist.document.domain.model.StatutDocument;

/** Implémente les cas d'usage de gestion des documents : déposer, consulter, valider, relancer. */
@Service
class GestionDocumentsService
		implements DeposerDocumentUseCase, ConsulterDocumentsUseCase, ValiderDocumentUseCase, RelancerAnalyseUseCase {

	private final DocumentPersistancePort documents;
	private final ExtractionTextePort extractionTexte;
	private final EvenementsDocumentPort evenements;

	GestionDocumentsService(DocumentPersistancePort documents, ExtractionTextePort extractionTexte,
			EvenementsDocumentPort evenements) {
		this.documents = documents;
		this.extractionTexte = extractionTexte;
		this.evenements = evenements;
	}

	@Override
	@Transactional
	public DocumentVue deposerPdf(String nomFichier, byte[] contenuPdf) {
		String texte = extractionTexte.extraireTextePdf(contenuPdf);
		if (texte == null || texte.isBlank()) {
			// TODO (plus tard) : OCR, ou envoi du PDF directement à un modèle multimodal
			throw new DocumentIllisibleException(
					"Aucun texte trouvé dans le PDF. S'agit-il d'un scan ? L'OCR n'est pas encore géré.");
		}
		return deposer(nomFichier, texte);
	}

	@Override
	@Transactional
	public DocumentVue deposerTexte(String nomFichier, String texte) {
		if (texte == null || texte.isBlank()) {
			throw new DocumentIllisibleException("Le texte du document est vide.");
		}
		return deposer(nomFichier, texte);
	}

	private DocumentVue deposer(String nomFichier, String texte) {
		Document document = documents.enregistrer(Document.nouveau(nomFichier, texte));
		// Publié dans la transaction : l'analyse ne démarrera qu'après le commit
		evenements.publier(new DocumentRecu(document.getId()));
		return DocumentVue.depuis(document);
	}

	@Override
	@Transactional(readOnly = true)
	public DocumentVue consulter(UUID id) {
		return DocumentVue.depuis(charger(id));
	}

	@Override
	@Transactional(readOnly = true)
	public List<DocumentVue> lister(StatutDocument statut) {
		List<Document> liste = statut == null ? documents.listerRecents() : documents.listerRecentsParStatut(statut);
		return liste.stream().map(DocumentVue::depuis).toList();
	}

	@Override
	@Transactional
	public DocumentVue valider(UUID id, DecisionValidation decision, String commentaire) {
		Document document = charger(id);
		document.valider(decision, commentaire);
		return DocumentVue.depuis(documents.enregistrer(document));
	}

	@Override
	@Transactional
	public DocumentVue relancer(UUID id) {
		Document document = charger(id);
		document.relancer();
		Document enregistre = documents.enregistrer(document);
		evenements.publier(new DocumentRecu(id));
		return DocumentVue.depuis(enregistre);
	}

	private Document charger(UUID id) {
		return documents.charger(id).orElseThrow(() -> new DocumentIntrouvableException(id));
	}

}
