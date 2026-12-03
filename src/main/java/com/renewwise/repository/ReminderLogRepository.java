
package com.renewwise.repository;

import com.renewwise.model.ReminderLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface ReminderLogRepository
        extends JpaRepository<ReminderLog, Long> {

    boolean existsByDocumentIdAndReminderTypeAndExpiryDate(
            Long documentId,
            String reminderType,
            LocalDate expiryDate
    );

    void deleteAllByDocumentId(Long documentId);
}
