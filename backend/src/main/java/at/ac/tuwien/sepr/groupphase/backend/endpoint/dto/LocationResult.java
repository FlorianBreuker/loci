package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.util.List;

public record LocationResult(
    List<String> locationNames,
    Double minLat,
    Double maxLat,
    Double minLon,
    Double maxLon
) {}