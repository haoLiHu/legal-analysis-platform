package com.legal.analysis.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "文档信息响应VO")
public class DocumentVO {

    @Schema(description = "文档ID")
    private Long id;

    @Schema(description = "原始文件名")
    private String originalName;

    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "文件类型")
    private String fileType;

    @Schema(description = "文件扩展名")
    private String fileExtension;

    @Schema(description = "上传用户名")
    private String uploadUsername;

    @Schema(description = "文档状态")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "文档描述")
    private String description;

    @Schema(description = "上传时间")
    private LocalDateTime createTime;

    public DocumentVO() {}

    public DocumentVO(Long id, String originalName, Long fileSize, String fileType, 
                     String fileExtension, String uploadUsername, Integer status, 
                     String description, LocalDateTime createTime) {
        this.id = id;
        this.originalName = originalName;
        this.fileSize = fileSize;
        this.fileType = fileType;
        this.fileExtension = fileExtension;
        this.uploadUsername = uploadUsername;
        this.status = status;
        this.description = description;
        this.createTime = createTime;
        this.statusDesc = getStatusDescription(status);
    }

    private String getStatusDescription(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "上传中";
            case 1: return "上传完成";
            case 2: return "分析中";
            case 3: return "分析完成";
            case 4: return "分析失败";
            default: return "未知状态";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getFileExtension() {
        return fileExtension;
    }

    public void setFileExtension(String fileExtension) {
        this.fileExtension = fileExtension;
    }

    public String getUploadUsername() {
        return uploadUsername;
    }

    public void setUploadUsername(String uploadUsername) {
        this.uploadUsername = uploadUsername;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
        this.statusDesc = getStatusDescription(status);
    }

    public String getStatusDesc() {
        return statusDesc;
    }

    public void setStatusDesc(String statusDesc) {
        this.statusDesc = statusDesc;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}