package org.example.photos_app.repository;
//
import org.example.photos_app.model.Hashtag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

//REPOSITORY PATTERN

@Repository
public interface HashtagRepository extends JpaRepository<Hashtag, Long> {

    List<Hashtag> findByTagIn(Collection<String> tags);
}
