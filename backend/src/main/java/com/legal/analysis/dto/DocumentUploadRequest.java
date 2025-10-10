package com.legal.analysis.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.web.multipart.MultipartFile;

@Schema(description = "文档上传请求DTO")
public class DocumentUploadRequest {

    @Schema(description = "上传的文件", required = true)
    private MultipartFile file;

    @Schema(description = "文档描述")
    private String description;

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}