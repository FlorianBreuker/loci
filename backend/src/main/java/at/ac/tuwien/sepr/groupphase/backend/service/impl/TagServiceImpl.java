package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PreferencesLocationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.TagRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TagService;
import at.ac.tuwien.sepr.groupphase.backend.service.validator.TagValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TagServiceImpl implements TagService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TagRepository tagRepository;
    private final TagValidator tagValidator;

    public TagServiceImpl(TagRepository tagRepository, TagValidator tagValidator) {
        this.tagRepository = tagRepository;
        this.tagValidator = tagValidator;
    }

    @Override
    @Transactional
    public Tag getOrCreateTag(String tagName, TagType type) throws ValidationException {
        tagValidator.validateForCreate(tagName);
        if (tagName == null) {
            return null;
        }
        Tag tag;

        String sanitizedName = tagName.trim().toLowerCase();
        Optional<Tag> optionalTag = tagRepository.findById(sanitizedName);

        if (optionalTag.isPresent()) {
            tag = optionalTag.get();
        } else {
            Tag newTag = new Tag();
            newTag.setName(sanitizedName);
            newTag.setType(type);
            tag = tagRepository.save(newTag);
        }
        return tag;
    }

    @Override
    @Transactional(readOnly = true)
    public PreferencesLocationDto getOptions() {
        List<String> preferences = new ArrayList<>();
        List<String> locations = new ArrayList<>();

        for (Tag tag : tagRepository.findAll()
        ) {
            if (tag.getType() == TagType.CONTENT) {
                preferences.add(tag.getName());
            } else if (tag.getType() == TagType.LOCATION) {
                locations.add(tag.getName());
            }
        }
        LOGGER.debug("userPreferences({})", preferences);
        LOGGER.debug("userLocations({})", locations);
        return new PreferencesLocationDto(
            preferences.toArray(new String[0]),
            locations.toArray(new String[0])
        );
    }
}

