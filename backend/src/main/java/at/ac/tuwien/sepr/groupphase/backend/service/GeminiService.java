package at.ac.tuwien.sepr.groupphase.backend.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface GeminiService {
    /**
     * Analyzes an uploaded image and generates significant tags using AI.
     *
     * @param imageUrl the url to the image file to analyze
     * @return a list of up to 20 generated tags
     */
    List<String> generateTagsFromImageUrl(String imageUrl);
}