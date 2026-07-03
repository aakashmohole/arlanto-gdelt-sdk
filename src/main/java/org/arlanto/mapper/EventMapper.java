package org.arlanto.mapper;

import org.arlanto.entity.EventEntity;
import org.arlanto.model.Event;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {
    public EventEntity toEntity(Event event) {

        EventEntity entity = new EventEntity();

        entity.setTitle(event.getTitle());
        entity.setUrl(event.getUrl());
        entity.setDomain(event.getDomain());
        entity.setLanguage(event.getLanguage());
        entity.setSourceCountry(event.getSourceCountry());
        entity.setSeenDate(event.getSeendate());
        entity.setTone(event.getTone());

        return entity;
    }
}
