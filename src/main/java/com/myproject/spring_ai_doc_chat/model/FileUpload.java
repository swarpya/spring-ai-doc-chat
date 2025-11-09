package com.myproject.spring_ai_doc_chat.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "fileuploads")
public class FileUpload {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String filename;

    public FileUpload() {}
    public FileUpload(String filename) { this.filename = filename; }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
}
