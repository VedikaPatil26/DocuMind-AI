
package com.vedika.documind.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vedika.documind.entity.DocumentRecord;

public interface DocumentRepository extends JpaRepository<DocumentRecord, Long> {

    List<DocumentRecord> findAllByOrderByUploadedAtDesc();

    long countByVerificationStatus(String status);
}
