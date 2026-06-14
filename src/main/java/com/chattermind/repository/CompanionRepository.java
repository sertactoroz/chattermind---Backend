package com.chattermind.repository;

import com.chattermind.domain.entity.Companion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CompanionRepository extends JpaRepository<Companion, String> {
    List<Companion> findByUserId(String userId);
    List<Companion> findByUserIdIsNull();

    @Query("SELECT c FROM Companion c WHERE c.userId IS NULL OR c.userId = :userId")
    List<Companion> findSystemOrByUserId(@Param("userId") String userId);
}
