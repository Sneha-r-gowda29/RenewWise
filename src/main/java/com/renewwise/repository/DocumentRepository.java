
package com.renewwise.repository;

import com.renewwise.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findAllByUserId(Long userId);

    Optional<Document> findByIdAndUserId(Long id, Long userId);

}
