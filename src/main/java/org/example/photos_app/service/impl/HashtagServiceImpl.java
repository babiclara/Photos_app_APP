package org.example.photos_app.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.Hashtag;
import org.example.photos_app.repository.HashtagRepository;
import org.example.photos_app.service.HashtagService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HashtagServiceImpl implements HashtagService {

    private final HashtagRepository hashtagRepository;
//
//    @Override
//    public Hashtag findOrCreate(String tag) {
//        if (tag == null) {
//            throw new IllegalArgumentException("Tag cannot be null");
//        }
//
//        String normalized = tag.trim();
//
//        if (normalized.isEmpty()) {
//            throw new IllegalArgumentException("Tag cannot be empty");
//        }
//
//        return hashtagRepository
//                .findByTag(normalized)
//                .orElseGet(() -> {
//                    Hashtag h = new Hashtag();
//                    h.setTag(normalized);
//                    return hashtagRepository.save(h);
//                });
//    }

    @Override
    public Set<Hashtag> findOrCreateAll(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Collections.emptySet();
        }

        List<String> normalizedTags = tags.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        if (normalizedTags.isEmpty()) {
            return Collections.emptySet();
        }

        List<Hashtag> existing = hashtagRepository.findByTagIn(normalizedTags);
        Map<String, Hashtag> existingByTag = existing.stream()
                .collect(Collectors.toMap(Hashtag::getTag, h -> h));

        Set<Hashtag> result = new HashSet<>(existing);

        for (String tag : normalizedTags) {
            if (!existingByTag.containsKey(tag)) {
                Hashtag newHashtag = new Hashtag();
                newHashtag.setTag(tag);
                Hashtag saved = hashtagRepository.save(newHashtag);
                result.add(saved);
            }
        }

        return result;
    }
}
