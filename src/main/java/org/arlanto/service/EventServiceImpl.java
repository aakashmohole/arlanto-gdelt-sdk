package org.arlanto.service;

import org.arlanto.entity.EventEntity;
import org.arlanto.logging.LogUtil;
import org.arlanto.mapper.EventMapper;
import org.arlanto.model.Event;
import org.arlanto.persistence.EventRepository;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventServiceImpl implements EventService{
    private final EventRepository repository;
    private final EventMapper mapper;

    private static final Logger logger =
            LogUtil.getLogger(EventServiceImpl.class);

    public EventServiceImpl(EventRepository repository, EventMapper eventMapper){
        this.repository = repository;
        this.mapper = eventMapper;
    }
    @Override
    public void save(Event event) {
        if (event.getUrl() != null && repository.findByUrl(event.getUrl()).isPresent()) {
            logger.info(
                    "Duplicate article skipped : {}",
                    event.getUrl()
            );
            return;
        }

        EventEntity entity = mapper.toEntity(event);
        repository.save(entity);

        logger.info(
                "Saved article : {}",
                entity.getTitle()
        );
    }
}
