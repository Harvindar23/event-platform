package com.eventplatform.event.repository;

import com.eventplatform.event.model.Event;
import com.eventplatform.event.model.EventStatus;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, UUID>, JpaSpecificationExecutor<Event> {

    Optional<Event> findBySourceAndEventId(String source, String eventId);

    @Modifying
    @Query("update Event e set e.status = :to where e.id in :ids and e.status = :from")
    int transitionStatus(@Param("ids") Collection<UUID> ids,
                         @Param("from") EventStatus from,
                         @Param("to") EventStatus to);
}
