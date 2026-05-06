package at.ac.tuwien.sepr.groupphase.backend.entity.imgbb;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ImgBbData(String id,
                        String title,
                        @JsonProperty("url_viewer")
                        String urlViewer,
                        String url,
                        @JsonProperty("display_url")
                        String displayUrl,
                        String width,
                        String height,
                        String size,
                        String time,
                        String expiration,
                        ImgBbImage image,
                        ImgBbImage thumb,
                        ImgBbImage medium,
                        @JsonProperty("delete_url")
                        String deleteUrl
) {
}
