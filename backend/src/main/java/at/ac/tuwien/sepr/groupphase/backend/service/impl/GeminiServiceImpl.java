package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.GeminiResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.service.GeminiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class GeminiServiceImpl implements GeminiService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GeminiServiceImpl.class);
    private final RestClient restClient;
    private final String apiKey;
    private final String apiUrl;

    public GeminiServiceImpl(
        @Value("${gemini.api.key}") String apiKey,
        @Value("${gemini.api.url}") String apiUrl) {
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.restClient = RestClient.create();
    }

    @Override
    public List<String> generateTagsFromImageUrl(String imageUrl) {
        LOGGER.info("Fetching image from URL to generate tags: {}", imageUrl);
        try {
            byte[] imageBytes = RestClient.create().get()
                .uri(imageUrl)
                .retrieve()
                .body(byte[].class);

            if (imageBytes == null) {
                throw new RuntimeException("Failed to download image");
            }

            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            String mimeType = "image/jpeg";

            String prompt = "Analyze this image and provide exactly 20 significant and highly relevant tags. Return ONLY a comma separated list of tags, nothing else.";

            Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                    Map.of("parts", List.of(
                        Map.of("text", prompt),
                        Map.of("inline_data", Map.of(
                            "mime_type", mimeType,
                            "data", base64Image
                        ))
                    ))
                )
            );

            GeminiResponseDto response = restClient.post()
                .uri(apiUrl + "?key=" + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(GeminiResponseDto.class);

            if (response != null && response.candidates() != null && !response.candidates().isEmpty()) {
                String tagsString = response.candidates().get(0).content().parts().get(0).text();
                return Arrays.stream(tagsString.split(","))
                    .map(String::trim)
                    .map(String::toLowerCase)
                    .map(tag -> tag.replace(" ", "-"))
                    .filter(tag -> !tag.isEmpty())
                    .toList();
            }
        } catch (Exception e) {
            LOGGER.error("Failed to generate tags from URL", e);
            throw new RuntimeException("Gemini API call failed", e);
        }
        return new ArrayList<>();
    }
}