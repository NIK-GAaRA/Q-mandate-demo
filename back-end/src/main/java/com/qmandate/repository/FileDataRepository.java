package com.qmandate.repository;

import com.qmandate.model.FileData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileDataRepository extends JpaRepository<FileData, Long> {
    // find all rows for a specific file id
    List<FileData> findByUploadedFile_Id(Long uploadedFileId);
}
