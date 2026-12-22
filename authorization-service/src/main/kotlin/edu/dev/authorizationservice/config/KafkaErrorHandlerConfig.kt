package edu.dev.authorizationservice.config

import org.apache.kafka.common.TopicPartition
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries

@Configuration
class KafkaErrorHandlerConfig {

    @Bean
    fun kafkaErrorHandler(
        kafkaTemplate: KafkaTemplate<String, String>
    ): DefaultErrorHandler {

        val recoverer = DeadLetterPublishingRecoverer(
            kafkaTemplate
        ) { record, _ ->
            TopicPartition(
                record.topic() + ".DLT",
                record.partition()
            )
        }

        recoverer.setFailIfSendResultIsError(true)

        val backOff = ExponentialBackOffWithMaxRetries(3)

        backOff.initialInterval = 1000L
        backOff.multiplier = 2.0
        backOff.maxInterval = 4000L

        return DefaultErrorHandler(recoverer, backOff)
    }
}