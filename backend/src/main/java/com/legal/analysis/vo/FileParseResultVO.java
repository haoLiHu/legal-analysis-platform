package com.legal.analysis.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "文件解析结果")
public class FileParseResultVO {

    @Schema(description = "解析结果ID")
    private Long id;

    @Schema(description = "文档ID")
    private Long fileId;

    @Schema(description = "解析后的文本内容")
    private String parsedText;

    @Schema(description = "解析状态 0-待解析 1-解析中 2-解析成功 3-解析失败")
    private Integer status;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "文本长度")
    private Integer textLength;

    @Schema(description = "解析耗时（毫秒）")
    private Long parseDuration;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    public FileParseResultVO() {}

    public FileParseResultVO(Long id, Long fileId, String parsedText, Integer status,
                             String errorMessage, Integer textLength, Long parseDuration,
                             LocalDateTime createTime) {
        this.id = id;
        this.fileId = fileId;
        this.parsedText = parsedText;
        this.status = status;
        this.errorMessage = errorMessage;
        this.textLength = textLength;
        this.parseDuration = parseDuration;
        this.createTime = createTime;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public String getParsedText() {
        return parsedText;
    }

    public void setParsedText(String parsedText) {
        this.parsedText = parsedText;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Integer getTextLength() {
        return textLength;
    }

    public void setTextLength(Integer textLength) {
        this.textLength = textLength;
    }

    public Long getParseDuration() {
        return parseDuration;
    }

    public void setParseDuration(Long parseDuration) {
        this.parseDuration = parseDuration;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
