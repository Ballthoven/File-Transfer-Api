package com.example.File_Sharing_Collab_with_JWT.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "file_access")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class FileAccess {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private String allowedUsername;

    public FileAccess(String fileName, String allowedUsername) {
        this.fileName = fileName;
        this.allowedUsername = allowedUsername;
    }
}
