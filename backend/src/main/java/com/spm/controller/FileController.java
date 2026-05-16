package com.spm.controller;

import com.spm.common.ApiResponse;
import com.spm.entity.FileRecord;
import com.spm.security.JwtUserDetails;
import com.spm.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "File", description = "文件管理")
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    public ApiResponse<FileRecord> upload(@RequestParam MultipartFile file,
                                           @RequestParam String entityType,
                                           @RequestParam Long entityId) {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        FileRecord record = fileService.uploadFile(file, entityType, entityId, user.getId());
        return ApiResponse.success(record);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除文件")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        fileService.deleteFile(id);
        return ApiResponse.success();
    }

    @GetMapping("/list")
    @Operation(summary = "根据实体获取文件")
    public ApiResponse<List<FileRecord>> getFiles(@RequestParam String entityType,
                                                   @RequestParam Long entityId) {
        List<FileRecord> files = fileService.getFiles(entityType, entityId);
        return ApiResponse.success(files);
    }

    // ===== 协作共享文件 =====

    @GetMapping("/shared")
    @Operation(summary = "获取协作共享文件")
    public ApiResponse<List<FileRecord>> getSharedFiles() {
        List<FileRecord> files = fileService.getSharedFiles();
        return ApiResponse.success(files);
    }

    @PostMapping("/shared/upload")
    @Operation(summary = "上传协作共享文件")
    public ApiResponse<FileRecord> uploadSharedFile(
            @RequestParam MultipartFile file,
            @RequestParam(required = false, defaultValue = "") String description) {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        FileRecord record = fileService.uploadSharedFile(file, description, user.getId());
        return ApiResponse.success(record);
    }

    @GetMapping("/download/{id}")
    @Operation(summary = "根据ID下载文件")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        FileRecord record = fileService.getFileById(id);
        Resource resource = fileService.downloadFile(id);
        String filename = record.getOriginalName() != null ? record.getOriginalName() : record.getFileName();
        String encodedName = URLEncoder.encode(filename, StandardCharsets.UTF_8)
                .replace("+", "%20");
        String contentType = record.getFileType() != null ? record.getFileType() : "application/octet-stream";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedName)
                .body(resource);
    }
}
