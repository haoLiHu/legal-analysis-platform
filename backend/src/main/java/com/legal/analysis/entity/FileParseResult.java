package com.legal.analysis.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "文件解析结果实体")
@TableName("file_parse_result")
public class FileParseResult extends BaseEntity {

    @Schema(description = "文档ID")
    @TableField("file_id")
    private Long fileId;

    @Schema(description = "原始文本内容")
    @TableField("raw_text")
    private String rawText;

    @Schema(description = "清洗后的文本内容")
    @TableField("parsed_text")
    private String parsedText;

    @Schema(description = "解析状态 0-待解析 1-解析中 2-解析成功 3-解析失败")
    private Integer status;

    @Schema(description = "错误信息")
    @TableField("error_message")
    private String errorMessage;

    @Schema(description = "文本长度（字符数）")
    @TableField("text_length")
    private Integer textLength;

    @Schema(description = "解析耗时（毫秒）")
    @TableField("parse_duration")
    private Long parseDuration;

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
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
}
