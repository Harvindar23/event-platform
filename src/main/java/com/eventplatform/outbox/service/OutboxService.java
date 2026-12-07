package com.eventplatform.outbox.service;

import com.eventplatform.outbox.model.OutboxEvent;
import com.eventplatform.outbox.model.OutboxMessage;
import com.eventplatform.outbox.repository.OutboxEventRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxService {

    private final OutboxEventRepository outboxEventRepository;

    public OutboxService(OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(OutboxMessage message) {
        outboxEventRepository.save(new OutboxEvent(message, Instant.now().truncatedTo(ChronoUnit.MICROS)));
    }
}
