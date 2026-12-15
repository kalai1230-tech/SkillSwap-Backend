package com.skillswap.backend.repository;

import com.skillswap.backend.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(
            Long senderId,
            Long receiverId,
            Long receiverId2,
            Long senderId2
    );

    @Query("SELECT COUNT(m) FROM Message m WHERE m.receiverId = :receiverId AND m.isRead = false")
    long countUnreadMessages(@Param("receiverId") Long receiverId);

    @Modifying
    @Transactional
    @Query("UPDATE Message m SET m.isRead = true WHERE m.receiverId = :receiverId AND m.senderId = :senderId AND m.isRead = false")
    int markMessagesAsRead(
            @Param("receiverId") Long receiverId,
            @Param("senderId") Long senderId
    );

    @Query("SELECT COUNT(m) FROM Message m")
    long countTotalMessages();

    @Modifying
    @Transactional
    @Query("DELETE FROM Message m WHERE m.senderId = :userId OR m.receiverId = :userId")
    void deleteMessagesByUserId(@Param("userId") Long userId);
}