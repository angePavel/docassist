package fr.docassist.document.adapter.in.web;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.docassist.document.application.port.in.ConsulterDocumentsUseCase;
import fr.docassist.document.application.port.in.DeposerDocumentUseCase;
import fr.docassist.document.application.port.in.DocumentVue;
import fr.docassist.document.application.port.in.RelancerAnalyseUseCase;
import fr.docassist.document.application.port.in.ValiderDocumentUseCase;
import fr.docassist.document.domain.model.DecisionValidation;
import fr.docassist.document.domain.model.StatutDocument;

/** Adaptateur entrant : API REST des documents. Il ne connaît que les ports entrants. */
@RestController
@RequestMapping("/api/documents")
class DocumentController {

	private final DeposerDocumentUseCase deposerDocument;
	private final ConsulterDocumentsUseCase consulterDocuments;
	private final ValiderDocumentUseCase validerDocument;
	private final RelancerAnalyseUseCase relancerAnalyse;

	DocumentController(DeposerDocumentUseCase deposerDocument, ConsulterDocumentsUseCase consulterDocuments,
			ValiderDocumentUseCase validerDocument, RelancerAnalyseUseCase relancerAnalyse) {
		this.deposerDocument = deposerDocument;
		this.consulterDocuments = consulterDocuments;
		this.validerDocument = validerDocument;
		this.relancerAnalyse = relancerAnalyse;
	}

	/** Dépôt d'un PDF. Répond 202 tout de suite : l'analyse se fait en arrière-plan. */
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<DocumentVue> deposerPdf(@RequestParam("fichier") MultipartFile fichier) throws IOException {
		return accepte(deposerDocument.deposerPdf(fichier.getOriginalFilename(), fichier.getBytes()));
	}

	/** Dépôt d'un texte brut : pratique pour tester avec les fichiers du dossier exemples/. */
	@PostMapping(path = "/texte", consumes = MediaType.TEXT_PLAIN_VALUE)
	ResponseEntity<DocumentVue> deposerTexte(@RequestParam(defaultValue = "document.txt") String nom,
			@RequestBody String texte) {
		return accepte(deposerDocument.deposerTexte(nom, texte));
	}

	/** Les 50 derniers documents, filtrables par statut (ex. ?statut=A_VALIDER). */
	@GetMapping
	List<DocumentVue> lister(@RequestParam(required = false) StatutDocument statut) {
		return consulterDocuments.lister(statut);
	}

	@GetMapping("/{id}")
	DocumentVue consulter(@PathVariable UUID id) {
		return consulterDocuments.consulter(id);
	}

	/** La décision du gestionnaire. */
	@PostMapping("/{id}/validation")
	DocumentVue valider(@PathVariable UUID id, @Valid @RequestBody DemandeValidation demande) {
		return validerDocument.valider(id, demande.decision(), demande.commentaire());
	}

	/** Relance l'analyse d'un document en ECHEC. */
	@PostMapping("/{id}/relancer")
	ResponseEntity<DocumentVue> relancer(@PathVariable UUID id) {
		return accepte(relancerAnalyse.relancer(id));
	}

	private static ResponseEntity<DocumentVue> accepte(DocumentVue document) {
		return ResponseEntity.accepted()
				.location(URI.create("/api/documents/" + document.id()))
				.body(document);
	}

	/** Corps de la requête de validation. */
	record DemandeValidation(@NotNull DecisionValidation decision, String commentaire) {
	}

}
