package com.sdcp.module.file.controller;

import com.sdcp.common.result.R;
import com.sdcp.module.file.dto.FileInfoDTO;
import com.sdcp.module.file.entity.FileInfo;
import com.sdcp.module.file.service.FileService;
import com.sdcp.security.RequireLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import cn.hutool.core.io.IoUtil;

import java.io.InputStream;
import java.net.URLEncoder;

@Api(tags = "文件管理")
@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @ApiOperation("上传文件")
    @RequireLogin
    @PostMapping("/upload")
    public R<FileInfoDTO> upload(@RequestParam("file") MultipartFile file) {
        return R.ok(fileService.upload(file));
    }

    @ApiOperation("下载文件")
    @GetMapping("/download/{fileId}")
    public ResponseEntity<byte[]> download(@PathVariable Long fileId) throws Exception {
        FileInfo fileInfo = fileService.getFileInfo(fileId);
        InputStream is = fileService.download(fileId);
        byte[] bytes = IoUtil.readBytes(is);
        IoUtil.close(is);

        String encodedName = URLEncoder.encode(fileInfo.getFileName(), "UTF-8").replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bytes);
    }
}
