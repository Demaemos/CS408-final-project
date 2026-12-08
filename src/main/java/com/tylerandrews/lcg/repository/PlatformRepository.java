package com.tylerandrews.lcg.repository;

import com.tylerandrews.lcg.model.Platform;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// LAYER: back end | repository | Provides database access to game platforms.
/**
 * Provides persistence operations for PlatformRepository records.
 */
public interface PlatformRepository extends JpaRepository<Platform, Long> {
    Optional<Platform> findByName(String name);
}