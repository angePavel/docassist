package fr.docassist.document.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import fr.docassist.document.application.port.out.DocumentPersistancePort;
import fr.docassist.document.domain.model.Document;
import fr.docassist.document.domain.model.StatutDocument;

/** Adaptateur sortant : implémente le port de persistance avec JPA et PostgreSQL. */
@Component
class DocumentPersistanceAdapter implements DocumentPersistancePort {

	private final DocumentJpaRepository jpaRepository;

	DocumentPersistanceAdapter(DocumentJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public Document enregistrer(Document document) {
		DocumentJpaEntity enregistree = jpaRepository.save(DocumentJpaEntity.depuis(document.etat()));
		return Document.reconstituer(enregistree.versEtat());
	}

	@Override
	public Optional<Document> charger(UUID id) {
		return jpaRepository.findById(id).map(entite -> Document.reconstituer(entite.versEtat()));
	}

	@Override
	public List<Document> listerRecents() {
		return versDomaine(jpaRepository.findTop50ByOrderByDateReceptionDesc());
	}

	@Override
	public List<Document> listerRecentsParStatut(StatutDocument statut) {
		return versDomaine(jpaRepository.findTop50ByStatutOrderByDateReceptionDesc(statut));
	}

	private static List<Document> versDomaine(List<DocumentJpaEntity> entites) {
		return entites.stream().map(e -> Document.reconstituer(e.versEtat())).toList();
	}

}
