package com.spm.service;

import com.spm.entity.FileRecord;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    FileRecord uploadFile(MultipartFile file, String entityType, Long entityId, Long uploadBy);

    void deleteFile(Long id);

    List<FileRecord> getFiles(String entityType, Long entityId);

    List<FileRecord> getSharedFiles();

    FileRecord uploadSharedFile(MultipartFile file, String description, Long uploadBy);

    Resource downloadFile(Long id);

    FileRecord getFileById(Long id);
}
