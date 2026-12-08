package com.tylerandrews.lcg.repository;

import com.tylerandrews.lcg.model.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// LAYER: back end | repository | Provides database access to team members.
/**
 * Provides persistence operations for TeamMemberRepository records.
 */
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    List<TeamMember> findAllByOrderBySortOrderAsc();
}