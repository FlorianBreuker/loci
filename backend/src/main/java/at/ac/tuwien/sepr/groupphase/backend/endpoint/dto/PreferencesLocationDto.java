package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;

public record PreferencesLocationDto(

    @NotNull(message = "Preferences must not be null")
    String[] preferences,

    @NotNull(message = "Locations must not be null")
    String[] locations
) {
}
