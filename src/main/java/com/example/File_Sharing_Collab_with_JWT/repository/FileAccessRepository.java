package com.example.File_Sharing_Collab_with_JWT.repository;

import com.example.File_Sharing_Collab_with_JWT.model.FileAccess;
import org.springframework.data.jpa.repository.JpaRepository;



import java.util.Optional;

public interface FileAccessRepository extends JpaRepository<FileAccess, Integer> {
    Optional<FileAccess> findByFileNameAndAllowedUsername(String fileName, String allowedUsername);
}
