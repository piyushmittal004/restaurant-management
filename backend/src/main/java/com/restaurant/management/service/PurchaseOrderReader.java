package com.restaurant.management.service;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class PurchaseOrderReader {

	private static final Logger log = LoggerFactory.getLogger(PurchaseOrderReader.class);

	private static final String PROMPT = """
		This photo is a handwritten restaurant purchase order. It may be written in English, Hindi, or both.
		Copy every ordered item exactly as written, one item per line, in this format:
		Item name — quantity unit
		Use the unit written on the paper, such as kg, g, Ltr, or pc. If no unit is written, give only the quantity.
		Do not add items that are not on the paper. Do not add headings, numbering, or any other text.
		If nothing can be read, reply with an empty response.
		""";

	private final String apiKey;
	private final String model;
	private final RestClient client;

	public PurchaseOrderReader(
		@Value("${app.gemini.api-key:}") String apiKey,
		@Value("${app.gemini.model:gemini-3.8-flash}") String model
	) {
		this.apiKey = apiKey == null ? "" : apiKey.trim();
		this.model = model;
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(10_000);
		factory.setReadTimeout(60_000);
		this.client = RestClient.builder().requestFactory(factory).build();
	}

	public boolean configured() {
		return !apiKey.isEmpty();
	}

	public String model() {
		return model;
	}

	public String read(byte[] photo, String contentType) {
		String mime = contentType == null || !contentType.startsWith("image/") ? "image/jpeg" : contentType;
		Map<String, Object> body = Map.of(
			"contents", List.of(Map.of("parts", List.of(
				Map.of("text", PROMPT),
				Map.of("inline_data", Map.of("mime_type", mime, "data", Base64.getEncoder().encodeToString(photo)))
			))),
			"generationConfig", Map.of("temperature", 0)
		);
		GeminiResponse response = client.post()
			.uri("https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent", model)
			.header("x-goog-api-key", apiKey)
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.body(GeminiResponse.class);
		if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
			return "";
		}
		GeminiContent content = response.candidates().get(0).content();
		if (content == null || content.parts() == null) {
			return "";
		}
		StringBuilder text = new StringBuilder();
		for (GeminiPart part : content.parts()) {
			if (part.text() != null) {
				text.append(part.text());
			}
		}
		return clean(text.toString());
	}

	static String clean(String text) {
		return text.replace("```", "").replace("\r", "").lines()
			.map(String::trim)
			.filter(line -> !line.isEmpty())
			.reduce((a, b) -> a + "\n" + b)
			.orElse("");
	}

	void logFailure(Exception exception) {
		log.warn("Could not read a purchase order photo: {}", exception.toString());
	}

	record GeminiResponse(List<GeminiCandidate> candidates) {
	}

	record GeminiCandidate(GeminiContent content) {
	}

	record GeminiContent(List<GeminiPart> parts) {
	}

	record GeminiPart(String text) {
	}
}
