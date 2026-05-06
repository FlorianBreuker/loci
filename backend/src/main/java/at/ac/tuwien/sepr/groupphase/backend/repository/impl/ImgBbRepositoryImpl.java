package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbResponse;
import at.ac.tuwien.sepr.groupphase.backend.repository.ImgBbRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Repository;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;

@Repository
public class ImgBbRepositoryImpl implements ImgBbRepository {
    private final RestClient restClient;
    private final String apiKey;

    public ImgBbRepositoryImpl(
        @Value("${imgbb.api.key}") String apiKey,
        @Value("${imgbb.api.url}") String apiUrl) {

        this.apiKey = apiKey;
        this.restClient = RestClient.builder()
            .baseUrl(apiUrl)
            .build();
    }

    public ImgBbResponse save(MultipartFile image) {
        try {
            String base64Image = Base64.getEncoder().encodeToString(image.getBytes());

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("image", base64Image);

            return restClient.post()
                .uri(uriBuilder -> uriBuilder.queryParam("key", apiKey).build())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body)
                .retrieve()
                .body(ImgBbResponse.class);

        } catch (IOException e) {
            throw new RuntimeException("Failed to process image file", e);
        }
    }
}