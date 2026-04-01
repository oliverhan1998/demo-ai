package com.sdcp.module.file.service;

import com.sdcp.common.exception.BizException;
import com.sdcp.common.result.ResultCode;
import com.sdcp.common.util.SecurityUtil;
import com.sdcp.config.MinioConfig;
import com.sdcp.module.file.dto.AttachmentDTO;
import com.sdcp.module.file.dto.FileInfoDTO;
import com.sdcp.module.file.entity.ContentAttachment;
import com.sdcp.module.file.entity.FileInfo;
import com.sdcp.module.file.repository.ContentAttachmentMapper;
import com.sdcp.module.file.repository.FileInfoMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.minio.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;
    private final FileInfoMapper fileInfoMapper;
    private final ContentAttachmentMapper contentAttachmentMapper;

    public FileInfoDTO upload(MultipartFile file) {
        try {
            String bucketName = minioConfig.getBucketName();
            ensureBucket(bucketName);

            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String objectName = datePath + "/" + UUID.randomUUID().toString().replace("-", "") + ext;

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            FileInfo fileInfo = new FileInfo();
            fileInfo.setFileName(originalName);
            fileInfo.setFileSize(file.getSize());
            fileInfo.setFileType(file.getContentType());
            fileInfo.setFileExt(ext);
            fileInfo.setBucketName(bucketName);
            fileInfo.setObjectName(objectName);
            fileInfo.setPathUrl("/api/file/download/" + null); // will update after insert
            fileInfo.setUploaderId(SecurityUtil.getCurrentUserId());
            fileInfoMapper.insert(fileInfo);

            fileInfo.setPathUrl("/api/file/download/" + fileInfo.getId());
            fileInfoMapper.updateById(fileInfo);

            return toDTO(fileInfo);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BizException(ResultCode.FILE_UPLOAD_FAILED);
        }
    }

    public InputStream download(Long fileId) {
        FileInfo fileInfo = fileInfoMapper.selectById(fileId);
        if (fileInfo == null) {
            throw new BizException(ResultCode.FILE_NOT_FOUND);
        }
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(fileInfo.getBucketName())
                    .object(fileInfo.getObjectName())
                    .build());
        } catch (Exception e) {
            log.error("文件下载失败", e);
            throw new BizException(ResultCode.FILE_NOT_FOUND);
        }
    }

    public FileInfo getFileInfo(Long fileId) {
        return fileInfoMapper.selectById(fileId);
    }

    public List<AttachmentDTO> getAttachments(String contentType, Long contentId) {
        List<ContentAttachment> attachments = contentAttachmentMapper.selectList(
                new LambdaQueryWrapper<ContentAttachment>()
                        .eq(ContentAttachment::getContentType, contentType)
                        .eq(ContentAttachment::getContentId, contentId)
                        .orderByAsc(ContentAttachment::getSortOrder));
        if (attachments.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> fileIds = attachments.stream()
                .map(ContentAttachment::getFileId)
                .collect(Collectors.toList());
        List<FileInfo> files = fileInfoMapper.selectBatchIds(fileIds);
        Map<Long, FileInfo> fileMap = files.stream()
                .collect(Collectors.toMap(FileInfo::getId, f -> f));
        return attachments.stream()
                .map(a -> {
                    FileInfo f = fileMap.get(a.getFileId());
                    if (f == null) return null;
                    AttachmentDTO dto = new AttachmentDTO();
                    dto.setFileId(f.getId());
                    dto.setFileName(f.getFileName());
                    dto.setFileSize(f.getFileSize());
                    dto.setFileType(f.getFileType());
                    dto.setPathUrl(f.getPathUrl());
                    return dto;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public void saveAttachments(String contentType, Long contentId, List<Long> fileIds) {
        // Remove existing
        contentAttachmentMapper.delete(
                new LambdaQueryWrapper<ContentAttachment>()
                        .eq(ContentAttachment::getContentType, contentType)
                        .eq(ContentAttachment::getContentId, contentId));
        // Insert new
        if (fileIds != null && !fileIds.isEmpty()) {
            for (int i = 0; i < fileIds.size(); i++) {
                ContentAttachment attachment = new ContentAttachment();
                attachment.setContentType(contentType);
                attachment.setContentId(contentId);
                attachment.setFileId(fileIds.get(i));
                attachment.setSortOrder(i);
                contentAttachmentMapper.insert(attachment);
            }
        }
    }

    private void ensureBucket(String bucketName) throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
    }

    private FileInfoDTO toDTO(FileInfo f) {
        FileInfoDTO dto = new FileInfoDTO();
        dto.setId(f.getId());
        dto.setFileName(f.getFileName());
        dto.setFileSize(f.getFileSize());
        dto.setFileType(f.getFileType());
        dto.setFileExt(f.getFileExt());
        dto.setPathUrl(f.getPathUrl());
        dto.setCreateTime(f.getCreateTime());
        return dto;
    }
}
