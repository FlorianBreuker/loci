package at.ac.tuwien.sepr.groupphase.backend.entity.imgbb;

public record ImgBbImage(
    String filename,
    String name,
    String mime,
    String extension,
    String url
) {
}
