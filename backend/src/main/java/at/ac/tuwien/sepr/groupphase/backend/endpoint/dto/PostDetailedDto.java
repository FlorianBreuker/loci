package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.enums.LocationAccuracy;

import java.time.LocalDateTime;

public record PostDetailedDto(
                Long id,

                String content,

                LocalDateTime createdAt,

                Double longitude,

                Double latitude,

                Integer iso,

                Double shutterSpeed,

                Double aperture,

                Double focalLength,

                String camera,

                LocationAccuracy locationAccuracy,

                LocalDateTime imageCreatedAt,

                String imageUrl,
            
                String username, 
                
                String displayName, 
                
                String avatarUrl) {
}