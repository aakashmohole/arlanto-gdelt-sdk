package org.arlanto.persistence;


import org.arlanto.entity.EventEntity;

import java.util.Optional;

public interface EventRepository {
    void save(EventEntity event);
    Optional<EventEntity> findByUrl(String url);
    boolean existsByUrl(String url);
}
