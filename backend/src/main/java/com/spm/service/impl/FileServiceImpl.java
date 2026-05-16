package com.spm.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.spm.common.BusinessException;
import com.spm.entity.FileRecord;
import com.spm.entity.SysUser;
import com.spm.mapper.FileRecordMapper;
import com.spm.mapper.SysUserMapper;
import com.spm.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileRecordMapper fileRecordMapper;
    private final SysUserMapper sysUserMapper;

    @Value("${file.upload-path:./uploads}")
    private String uploadPath;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileRecord uploadFile(MultipartFile file, String entityType, Long entityId, Long uploadBy) {
        return doUpload(file, entityType, entityId, uploadBy, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileRecord uploadSharedFile(MultipartFile file, String description, Long uploadBy) {
        return doUpload(file, "collaboration", 0L, uploadBy, description);
    }

    private FileRecord doUpload(MultipartFile file, String entityType, Long entityId,
                                 Long uploadBy, String description) {
        if (file.isEmpty()) {
            throw new BusinessException("file is empty");
        }

        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }
        String storedName = UUID.randomUUID().toString() + extension;

        String dateDir = DateUtil.format(DateUtil.date(LocalDate.now()), "yyyy/MM/dd");
        String fullDirPath = uploadPath + File.separator + dateDir;
        File dir = new File(fullDirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String fullPath = fullDirPath + File.separator + storedName;
        try {
            file.transferTo(new File(fullPath));
        } catch (IOException e) {
            throw new BusinessException("file upload failed: " + e.getMessage());
        }

        FileRecord record = new FileRecord();
        record.setFileName(storedName);
        record.setOriginalName(originalName);
        record.setDescription(description);
        record.setFilePath(fullPath);
        record.setFileSize(file.getSize());
        record.setFileType(file.getContentType());
        record.setEntityType(entityType);
        record.setEntityId(entityId);
        record.setUploadBy(uploadBy);

        fileRecordMapper.insert(record);

        // 填充上传人姓名
        SysUser uploader = sysUserMapper.selectById(uploadBy);
        if (uploader != null) {
            record.setUploadByName(uploader.getRealName());
        }

        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFile(Long id) {
        FileRecord record = fileRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("file not found");
        }

        File physicalFile = new File(record.getFilePath());
        if (physicalFile.exists()) {
            physicalFile.delete();
        }

        fileRecordMapper.deleteById(id);
    }

    @Override
    public List<FileRecord> getFiles(String entityType, Long entityId) {
        LambdaQueryWrapper<FileRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileRecord::getEntityType, entityType)
                .eq(FileRecord::getEntityId, entityId)
                .orderByDesc(FileRecord::getCreateTime);
        return enrichWithUploader(fileRecordMapper.selectList(wrapper));
    }

    @Override
    public List<FileRecord> getSharedFiles() {
        LambdaQueryWrapper<FileRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileRecord::getEntityType, "collaboration")
                .orderByDesc(FileRecord::getCreateTime);
        return enrichWithUploader(fileRecordMapper.selectList(wrapper));
    }

    @Override
    public FileRecord getFileById(Long id) {
        FileRecord record = fileRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("file not found");
        }
        return record;
    }

    @Override
    public Resource downloadFile(Long id) {
        FileRecord record = getFileById(id);
        File file = new File(record.getFilePath());
        if (!file.exists()) {
            throw new BusinessException("file not found on disk");
        }
        return new FileSystemResource(file);
    }

    private List<FileRecord> enrichWithUploader(List<FileRecord> records) {
        for (FileRecord r : records) {
            if (r.getUploadBy() != null) {
                SysUser u = sysUserMapper.selectById(r.getUploadBy());
                if (u != null) {
                    r.setUploadByName(u.getRealName());
                }
            }
        }
        return records;
    }
}
