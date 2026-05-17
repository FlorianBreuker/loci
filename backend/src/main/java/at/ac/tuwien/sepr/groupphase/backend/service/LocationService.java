package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationResult;

public interface LocationService {
    LocationResult getLocationDetails(Double latitude, Double longitude);
}