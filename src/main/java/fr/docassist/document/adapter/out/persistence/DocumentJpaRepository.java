package fr.docassist.document.adapter.out.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.docassist.document.domain.model.StatutDocument;

/** Repository Spring Data : détail technique de l'adaptateur, invisible du reste de l'application. */
interface DocumentJpaRepository extends JpaRepository<DocumentJpaEntity, UUID> {

	List<DocumentJpaEntity> findTop50ByOrderByDateReceptionDesc();

	List<DocumentJpaEntity> findTop50ByStatutOrderByDateReceptionDesc(StatutDocument statut);

}
