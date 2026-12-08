package com.tylerandrews.lcg.repository;

import com.tylerandrews.lcg.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

// LAYER: back end | repository | Persists games and supports catalog search queries.
/**
 * Provides persistence operations for GameRepository records.
 */
public interface GameRepository extends JpaRepository<Game, Long>, JpaSpecificationExecutor<Game> {
    boolean existsBySlug(String slug);
    Optional<Game> findBySlug(String slug);
}