package com.example.File_Sharing_Collab_with_JWT.driver;


import com.example.File_Sharing_Collab_with_JWT.model.FileAccess;
import com.example.File_Sharing_Collab_with_JWT.repository.FileAccessRepository;
import com.example.File_Sharing_Collab_with_JWT.service.FileStorageService;
import lombok.Data;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;


@RestController
@RequestMapping("/files")
public class FileDriver {

    @Autowired
    private FileAccessRepository fileAccessRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
        String fileName = fileStorageService.storageFile(file);
        Authentication auth  = SecurityContextHolder.getContext().getAuthentication();
        fileAccessRepository.save(new FileAccess(fileName, auth.getName()));
        return fileName;
    }
    @Data
    static class ShareRequest {
        public String fileName;
        public String targetUser;
    }
@PostMapping("/share")
public ResponseEntity<String> shareFile(@RequestBody ShareRequest request) {

    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String currentUsername = auth.getName();


    String fileName = request.fileName;
    String targetUser = request.targetUser;

    System.out.println("\n========== SHARE DEBUG ==========");
    System.out.println("User: " + currentUsername);
    System.out.println("Sharing File: " + fileName);
    System.out.println("With: " + targetUser);


    java.util.Optional<com.example.File_Sharing_Collab_with_JWT.model.FileAccess> existingAccess = fileAccessRepository
            .findByFileNameAndAllowedUsername(fileName, currentUsername);

    if (existingAccess.isEmpty()) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not allowed to share this file.");
    }

    fileAccessRepository.save(new com.example.File_Sharing_Collab_with_JWT.model.FileAccess(fileName, targetUser));

    return ResponseEntity.ok("Shared with " + targetUser);
}

    @GetMapping("/download/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        System.out.println("\n========== DEBUG START ==========");
        System.out.println(" receiver -> " + username);
        System.out.println(" file     -> " + fileName);

        System.out.println(" DUMPING DATABASE TABLE (file_access):");
        var allRows = fileAccessRepository.findAll();

        if (allRows.isEmpty()) {
            System.out.println("   Omor !! The Database is EMPTY! Upload didn't save shit");
        } else {
            for (com.example.File_Sharing_Collab_with_JWT.model.FileAccess row : allRows) {
                System.out.println("   Row ID " + row.getId() + ": File=[" + row.getFileName() + "] User=[" + row.getAllowedUsername() + "]");
            }
        }

        boolean isAllowed = fileAccessRepository
                .findByFileNameAndAllowedUsername(fileName, auth.getName())
                .isPresent();

        System.out.println("RESULT: Allowed? -> " + isAllowed);
        System.out.println("========== DEBUG END ==========\n");

        if (!isAllowed) {
            System.out.println("BLOCKING REQUEST: User is NOT allowed!");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        else {
            System.out.println(" PASSING REQUEST: User is allowed. Attempting to read file...");
        }

        try {
            Path filepath = fileStorageService.loadFile(fileName);

            System.out.println(" LOOKING FOR FILE AT: " + filepath.toAbsolutePath());

            Resource resource = new UrlResource(filepath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType("application/octet-stream"))
                        .body(resource);
            }
        } catch (MalformedURLException e) {
            System.err.println("Bad Url path" + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return ResponseEntity.notFound().build();
    }
}
