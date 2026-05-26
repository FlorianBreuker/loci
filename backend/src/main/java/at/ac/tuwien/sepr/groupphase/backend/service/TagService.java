package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PreferencesLocationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

public interface TagService {
    /**
     * Creates a new tag or returns the existing one.
     *
     * @param tagName the name of the mend tag
     * @param type    the type of the mend tag
     * @return the newly created or already persisted tag
     */
    Tag getOrCreateTag(String tagName, TagType type) throws ValidationException;

    /**
     * Retrieves the recently popular tags.
     *
     * @param days the period
     * @param limit how many tags to retrieve
     * @return all available tags
     */
    PreferencesLocationDto getOptions(int days, int limit);
}
