package com.tylerandrews.lcg.repository;

import com.tylerandrews.lcg.model.Platform;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Provides persistence operations for PlatformRepository records.
 */
public interface PlatformRepository extends JpaRepository<Platform, Long> {
    Optional<Platform> findByName(String name);
}