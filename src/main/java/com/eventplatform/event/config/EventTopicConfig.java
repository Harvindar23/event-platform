package com.eventplatform.event.config;

import com.eventplatform.event.constants.EventConstants;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class EventTopicConfig {

    @Bean
    public NewTopic eventsTopic(@Value("${eventplatform.kafka.events-partitions}") int partitions,
                                @Value("${eventplatform.kafka.replication-factor}") int replicationFactor) {
        return TopicBuilder.name(EventConstants.TOPIC_EVENTS)
                .partitions(partitions)
                .replicas(replicationFactor)
                .build();
    }
}
