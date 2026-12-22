package edu.dev.authorizationservice.repository

import edu.dev.authorizationservice.model.Card

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CardRepository : JpaRepository<Card, UUID> {
}