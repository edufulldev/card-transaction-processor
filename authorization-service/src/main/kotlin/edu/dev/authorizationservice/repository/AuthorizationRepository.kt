package edu.dev.authorizationservice.repository

import edu.dev.authorizationservice.model.Authorization
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface AuthorizationRepository : JpaRepository<Authorization, UUID> {
}