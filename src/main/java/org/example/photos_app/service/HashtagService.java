package org.example.photos_app.service;

import org.example.photos_app.model.Hashtag;

import java.util.List;
import java.util.Set;

public interface HashtagService {

//    Hashtag findOrCreate(String tag);

    Set<Hashtag> findOrCreateAll(List<String> tags);
}
