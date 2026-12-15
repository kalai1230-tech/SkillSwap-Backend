package com.skillswap.backend.repository;

import com.skillswap.backend.SkillRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

public interface SkillRequestRepository extends JpaRepository<SkillRequest, Long> {

    @Query("SELECT COUNT(s) FROM SkillRequest s WHERE LOWER(s.status) = 'accepted'")
    long countAcceptedRequests();

    @Query("SELECT COUNT(s) FROM SkillRequest s WHERE LOWER(s.status) = 'pending'")
    long countPendingRequests();

    @Query("SELECT COUNT(s) FROM SkillRequest s WHERE LOWER(s.status) = 'rejected'")
    long countRejectedRequests();

    @Modifying
    @Transactional
    @Query("DELETE FROM SkillRequest s WHERE s.senderId = :userId OR s.receiverId = :userId")
    void deleteRequestsByUserId(@Param("userId") Long userId);
}