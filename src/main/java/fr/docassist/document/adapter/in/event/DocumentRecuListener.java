package fr.docassist.document.adapter.in.event;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import fr.docassist.document.application.port.in.AnalyserDocumentUseCase;
import fr.docassist.document.domain.event.DocumentRecu;

/**
 * Adaptateur entrant : un événement déclenche un cas d'usage, comme une requête HTTP le ferait.
 *
 * Exécuté après le commit du dépôt, dans un autre thread (@Async). Spring Modulith marque
 * l'événement comme traité quand la méthode se termine, et le rejoue au redémarrage sinon.
 */
@Component
class DocumentRecuListener {

	private final AnalyserDocumentUseCase analyserDocument;

	DocumentRecuListener(AnalyserDocumentUseCase analyserDocument) {
		this.analyserDocument = analyserDocument;
	}

	@Async
	@TransactionalEventListener
	public void surDocumentRecu(DocumentRecu evenement) { // public : intercepté par les proxys @Async et Modulith
		analyserDocument.analyser(evenement.documentId());
	}

}
