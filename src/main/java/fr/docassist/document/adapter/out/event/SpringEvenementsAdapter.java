package fr.docassist.document.adapter.out.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import fr.docassist.document.application.port.out.EvenementsDocumentPort;
import fr.docassist.document.domain.event.EvenementDocument;

/**
 * Adaptateur sortant : publication des événements via Spring.
 * Spring Modulith les enregistre en base, et les rejoue au redémarrage s'ils n'ont pas été traités.
 */
@Component
class SpringEvenementsAdapter implements EvenementsDocumentPort {

	private final ApplicationEventPublisher publisher;

	SpringEvenementsAdapter(ApplicationEventPublisher publisher) {
		this.publisher = publisher;
	}

	@Override
	public void publier(EvenementDocument evenement) {
		publisher.publishEvent(evenement);
	}

}
