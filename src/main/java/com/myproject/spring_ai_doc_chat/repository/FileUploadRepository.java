package com.myproject.spring_ai_doc_chat.repository; // This package

import com.myproject.spring_ai_doc_chat.model.FileUpload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface FileUploadRepository extends JpaRepository<FileUpload, UUID> {
    // That's it!
}