package com.ms.controller;

import com.ms.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService; // inject service

    @PostMapping("/contacts")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file)  {

        try {
            uploadService.handleUpload(file);  // call service method to handle file upload
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return ResponseEntity.ok("File uploaded successfully");
    }
}