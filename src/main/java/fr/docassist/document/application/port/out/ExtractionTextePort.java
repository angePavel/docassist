package fr.docassist.document.application.port.out;

/** Port SORTANT : extraire le texte d'un PDF. */
@FunctionalInterface
public interface ExtractionTextePort {

	/** @return le texte trouvé, éventuellement vide (PDF scanné par exemple) */
	String extraireTextePdf(byte[] contenuPdf);

}
