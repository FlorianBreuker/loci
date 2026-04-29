package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.imgbb.ImgBbResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ImgBbRepository {

    /**
     * Save an image to imgbb using their <a href="https://api.imgbb.com/">API</a>.
     *
     * @param image the image to be persisted
     * @return the ImgBbResponse
     */
    ImgBbResponse save(MultipartFile image);
}
