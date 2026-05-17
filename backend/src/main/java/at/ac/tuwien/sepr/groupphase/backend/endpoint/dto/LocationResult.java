package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public record LocationResult(
    String name,
    Double minLat,
    Double maxLat,
    Double minLon,
    Double maxLon
) {}