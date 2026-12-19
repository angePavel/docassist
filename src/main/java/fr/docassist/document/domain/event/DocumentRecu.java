package fr.docassist.document.domain.event;

import java.util.UUID;

/** Un document vient d'être déposé (ou relancé) et attend son analyse. */
public record DocumentRecu(UUID documentId) implements EvenementDocument {
}
