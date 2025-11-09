package com.myproject.spring_ai_doc_chat.model; // This package

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "file_uploads")
public class FileUpload {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String filename;

    // --- Constructors ---
    public FileUpload() {
    }

    public FileUpload(String filename) {
        this.filename = filename;
    }

    // --- Getters and Setters ---
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }
}