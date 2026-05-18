package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationResult;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NominatimResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class NominatimLocationServiceImpl implements LocationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NominatimLocationServiceImpl.class);
    private final RestClient restClient;

    public NominatimLocationServiceImpl() {
        this.restClient = RestClient.create();
    }

    @Override
    public LocationResult getLocationDetails(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }

        try {
            String url = String.format("https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%s&lon=%s", latitude, longitude);

            NominatimResponseDto response = restClient.get()
                .uri(url)
                .header("User-Agent", "GroupPhaseBackendApp/1.0 (Student Project)")
                .header("Accept-Language", "en-US,en;q=0.9")
                .retrieve()
                .body(NominatimResponseDto.class);

            if (response != null) {
                String name = null;
                if (response.address() != null) {
                    NominatimResponseDto.Address addr = response.address();
                    if (addr.city() != null) {
                        name = addr.city();
                    } else if (addr.town() != null) {
                        name = addr.town();
                    } else if (addr.village() != null) {
                        name = addr.village();
                    } else if (addr.state() != null) {
                        name = addr.state();
                    } else if (addr.country() != null) {
                        name = addr.country();
                    }
                }


                Double minLat = null;
                Double maxLat = null;
                Double minLon = null;
                Double maxLon = null;
                if (response.boundingBox() != null && response.boundingBox().size() == 4) {
                    minLat = Double.parseDouble(response.boundingBox().get(0));
                    maxLat = Double.parseDouble(response.boundingBox().get(1));
                    minLon = Double.parseDouble(response.boundingBox().get(2));
                    maxLon = Double.parseDouble(response.boundingBox().get(3));
                }

                if (name != null) {
                    return new LocationResult(name, minLat, maxLat, minLon, maxLon);
                }
            }
        } catch (
            Exception e) {
            LOGGER.error("Failed to reverse geocode coordinates with Nominatim", e);
        }
        return null;
    }
}