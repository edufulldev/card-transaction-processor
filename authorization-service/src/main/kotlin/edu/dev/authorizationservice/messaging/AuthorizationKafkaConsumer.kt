package edu.dev.authorizationservice.messaging

import edu.dev.authorizationservice.dto.AuthorizationRequest
import edu.dev.authorizationservice.service.AuthorizationService
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

@Component
class AuthorizationKafkaConsumer(

    private val authorizationService: AuthorizationService,
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val objectMapper: ObjectMapper
) {

    @Value("\${app.kafka.topics.transaction-result}")
    private lateinit var resultTopic: String

    @KafkaListener(topics = ["\${app.kafka.topics.transaction-requested}"])
    fun consume(payload: String) {

        val request = objectMapper.readValue(
            payload,
            AuthorizationRequest::class.java
        )

        val result = authorizationService.authorize(request)
        val response = objectMapper.writeValueAsString(result)

        kafkaTemplate.send(
            resultTopic,
            result.transactionId.toString(),
            response
        ).join()
    }
}