package com.tylerandrews.lcg.repository;

import com.tylerandrews.lcg.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// LAYER: back end | repository | Provides database access to game genres.
/**
 * Provides persistence operations for GenreRepository records.
 */
public interface GenreRepository extends JpaRepository<Genre, Long> {
    Optional<Genre> findByName(String name);
}