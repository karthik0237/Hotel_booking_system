package com.karthik.hotelbooking.repository;

import com.karthik.hotelbooking.model.Notification;
import com.karthik.hotelbooking.model.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserId(Long userId);
    
    List<Notification> findByEmail(String email);
    
    List<Notification> findByType(NotificationType type);
    
    List<Notification> findByBookingId(Long bookingId);
    
    List<Notification> findBySentFalse();
    
    List<Notification> findByUserIdAndSentTrue(Long userId);
    
    @Query("SELECT n FROM Notification n WHERE n.sent = false AND n.sendError IS NULL ORDER BY n.createdAt ASC")
    List<Notification> findUnsentNotifications();
}

