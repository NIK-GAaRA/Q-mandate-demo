package com.qmandate.controller;

import com.qmandate.model.FileData;
import com.qmandate.model.UploadedFile;
import com.qmandate.repository.UploadedFileRepository;
import com.qmandate.service.FileService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;
    private final UploadedFileRepository uploadedFileRepository;

    public FileController(FileService fileService, UploadedFileRepository uploadedFileRepository) {
        this.fileService = fileService;
        this.uploadedFileRepository = uploadedFileRepository;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {
        try {
            UploadedFile saved = fileService.saveFileAndRows(file);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Upload failed: " + e.getMessage());
        }
    }

    @GetMapping
    public List<UploadedFile> allFiles() {
        return uploadedFileRepository.findAll();
    }

    @GetMapping("/{id}/data")
    public List<FileData> fileRows(@PathVariable Long id) {
        return fileService.getFileRows(id);
    }

    // ------------------ Convert CSV ------------------
    @GetMapping("/{id}/convert")
    public ResponseEntity<byte[]> convertFile(@PathVariable Long id) {
        byte[] csvBytes = fileService.convertFileToCsv(id);

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"converted_file.csv\"");
        headers.set(HttpHeaders.CONTENT_TYPE, "text/csv");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvBytes);
    }
}
