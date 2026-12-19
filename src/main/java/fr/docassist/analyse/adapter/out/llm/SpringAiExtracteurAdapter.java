package fr.docassist.analyse.adapter.out.llm;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;

import fr.docassist.analyse.application.port.out.ExtracteurIaPort;
import fr.docassist.analyse.domain.exception.ModeleIndisponibleException;
import fr.docassist.analyse.domain.model.FactureReparation;

/** Adaptateur sortant : lecture d'une facture par un LLM via Spring AI. */
@Component
class SpringAiExtracteurAdapter implements ExtracteurIaPort {

	private final ChatClient chatClient;
	private final Resource prompt;

	SpringAiExtracteurAdapter(ChatClient.Builder chatClientBuilder,
			@Value("classpath:/prompts/extraction-facture.st") Resource prompt) {
		this.chatClient = chatClientBuilder
				.defaultAdvisors(new SimpleLoggerAdvisor())
				.build();
		this.prompt = prompt;
	}

	@Override
	public FactureReparation extraire(String texte) {
		try {
			return chatClient.prompt()
					.system(prompt)
					.user(texte)
					.call()
					.entity(FactureReparation.class);
		}
		catch (ResourceAccessException e) {
			throw new ModeleIndisponibleException("Le modèle d'extraction est injoignable : " + e.getMessage(), e);
		}
	}

}
