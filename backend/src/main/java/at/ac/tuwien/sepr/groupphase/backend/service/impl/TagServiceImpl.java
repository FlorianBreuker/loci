package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Tag;
import at.ac.tuwien.sepr.groupphase.backend.entity.enums.TagType;
import at.ac.tuwien.sepr.groupphase.backend.repository.TagRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    public TagServiceImpl(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Override
    @Transactional
    public Tag getOrCreateTag(String tagName, TagType type) {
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
}

