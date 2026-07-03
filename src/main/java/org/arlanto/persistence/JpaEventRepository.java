package org.arlanto.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.arlanto.entity.EventEntity;

import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaEventRepository  implements  EventRepository{

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void save(EventEntity event) {
        if (event.getId() == null) {
            entityManager.persist(event);
        } else {
            entityManager.merge(event);
        }
    }

    @Override
    public Optional<EventEntity> findByUrl(String url) {
        var list = entityManager.createQuery(
                "FROM EventEntity WHERE url = :url",
                EventEntity.class
        ).setParameter("url",url).getResultList();

        if (list.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(list.get(0));
    }

    @Override
    public boolean existsByUrl(String url) {
        return !entityManager.createQuery(
                        "FROM EventEntity WHERE url=:url",
                        EventEntity.class)
                .setParameter("url", url)
                .getResultList()
                .isEmpty();
    }
}
