package fr.docassist.document.adapter.out.pdf;

import java.util.stream.Collectors;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;

import fr.docassist.document.application.port.out.ExtractionTextePort;

/** Adaptateur sortant : lecture des PDF, page par page, avec le lecteur de Spring AI (PDFBox). */
@Component
class PdfExtractionTexteAdapter implements ExtractionTextePort {

	@Override
	public String extraireTextePdf(byte[] contenuPdf) {
		ByteArrayResource pdf = new ByteArrayResource(contenuPdf) {
			@Override
			public String getFilename() {
				return "document.pdf"; // le lecteur s'en sert pour ses métadonnées
			}
		};
		return new PagePdfDocumentReader(pdf).get().stream()
				.map(Document::getText)
				.filter(t -> t != null && !t.isBlank())
				.collect(Collectors.joining("\n\n"));
	}

}
