package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PreferencesLocationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;

public interface TagService {
    /**
     * Creates a new tag or returns the existing one.
     *
     * @param tagName the name of the mend tag
     * @param type    the type of the mend tag
     * @return the newly created or already persisted tag
     */
    Tag getOrCreateTag(String tagName, TagType type);

    /**
     * Retrieves all tags available to the user.
     *
     * @return all available tags
     */
    PreferencesLocationDto getOptions();
}
