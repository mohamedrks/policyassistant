package com.example.policyassistant.client.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.policyassistant.client.domain.Client;

/** Provides persistence operations for clients. */
public interface ClientRepository extends JpaRepository<Client, UUID> {
}
