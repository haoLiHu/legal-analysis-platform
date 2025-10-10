package com.legal.analysis.controller;

import com.legal.analysis.dto.DocumentQueryDTO;
import com.legal.analysis.entity.FileParseResult;
import com.legal.analysis.service.DocumentService;
import com.legal.analysis.service.FileParseService;
import com.legal.analysis.service.UserService;
import com.legal.analysis.utils.JwtUtils;
import com.legal.analysis.utils.R;
import com.legal.analysis.vo.DocumentVO;
import com.legal.analysis.vo.FileParseResultVO;
import com.legal.analysis.vo.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "文档管理接口", description = "文档上传、查询、删除等操作")
@RestController
@RequestMapping("/document")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private FileParseService fileParseService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Operation(summary = "上传文档", description = "上传法律文档文件")
    @PostMapping("/upload")
    public R<DocumentVO> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description,
            HttpServletRequest request) {
        
        // 获取当前用户信息
        String token = getTokenFromRequest(request);
        Long userId = null;
        String username = null;
        
        if (token != null && jwtUtils.validateToken(token)) {
            username = jwtUtils.getUsernameFromToken(token);
            userId = jwtUtils.getUserIdFromToken(token);
        } else {
            // 如果没有token，使用默认用户（admin）
            username = "admin";
            userId = 1L;
        }
        
        DocumentVO result = documentService.uploadDocument(file, description, userId, username);
        return R.success("文档上传成功", result);
    }

    @Operation(summary = "分页获取文档列表", description = "支持搜索、状态过滤、日期范围查询")
    @GetMapping("/list")
    public R<PageResult<DocumentVO>> getDocumentList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        
        // 获取当前用户信息
        String token = getTokenFromRequest(request);
        Long userId = null;
        
        if (token != null && jwtUtils.validateToken(token)) {
            userId = jwtUtils.getUserIdFromToken(token);
        } else {
            userId = 1L; // 默认用户ID
        }
        
        // 构建查询参数
        DocumentQueryDTO queryDTO = new DocumentQueryDTO();
        queryDTO.setPage(page);
        queryDTO.setSize(size);
        queryDTO.setKeyword(keyword);
        queryDTO.setStatus(status);
        queryDTO.setStartDate(startDate);
        queryDTO.setEndDate(endDate);
        queryDTO.setUserId(userId); // 只查询当前用户的文档
        
        PageResult<DocumentVO> result = documentService.getDocumentList(queryDTO);
        return R.success("获取文档列表成功", result);
    }

    @Operation(summary = "获取文档列表（旧接口，兼容性保留）", description = "获取当前用户的文档列表")
    @GetMapping("/list-old")
    public R<List<DocumentVO>> getDocumentListOld(HttpServletRequest request) {
        // 获取当前用户信息
        String token = getTokenFromRequest(request);
        Long userId = null;
        
        if (token != null && jwtUtils.validateToken(token)) {
            userId = jwtUtils.getUserIdFromToken(token);
        } else {
            userId = 1L; // 默认用户ID
        }
        
        List<DocumentVO> documents = documentService.getUserDocuments(userId);
        return R.success("获取文档列表成功", documents);
    }

    @Operation(summary = "获取所有文档", description = "管理员获取所有文档列表")
    @GetMapping("/all")
    public R<List<DocumentVO>> getAllDocuments() {
        List<DocumentVO> documents = documentService.getAllDocuments();
        return R.success("获取所有文档成功", documents);
    }

    @Operation(summary = "删除文档", description = "删除指定文档")
    @DeleteMapping("/{id}")
    public R<String> deleteDocument(@PathVariable Long id, HttpServletRequest request) {
        // 获取当前用户信息
        String token = getTokenFromRequest(request);
        Long userId = null;
        
        if (token != null && jwtUtils.validateToken(token)) {
            userId = jwtUtils.getUserIdFromToken(token);
        } else {
            userId = 1L; // 默认用户ID
        }
        
        boolean success = documentService.deleteDocument(id, userId);
        if (success) {
            return R.success("文档删除成功");
        } else {
            return R.error("文档删除失败");
        }
    }

    @Operation(summary = "获取文档详情", description = "根据ID获取文档详细信息")
    @GetMapping("/{id}")
    public R<DocumentVO> getDocumentDetail(@PathVariable Long id) {
        var document = documentService.getById(id);
        if (document == null) {
            return R.error("文档不存在");
        }

        DocumentVO vo = new DocumentVO(
            document.getId(),
            document.getOriginalName(),
            document.getFileSize(),
            document.getFileType(),
            document.getFileExtension(),
            document.getUploadUsername(),
            document.getStatus(),
            document.getDescription(),
            document.getCreateTime()
        );

        return R.success("获取文档详情成功", vo);
    }

    @Operation(summary = "分析文档", description = "对指定文档进行分析")
    @PostMapping("/{id}/analyze")
    public R<String> analyzeDocument(@PathVariable Long id, HttpServletRequest request) {
        // 获取当前用户信息
        String token = getTokenFromRequest(request);
        Long userId = null;

        if (token != null && jwtUtils.validateToken(token)) {
            userId = jwtUtils.getUserIdFromToken(token);
        } else {
            userId = 1L; // 默认用户ID
        }
        

        // 检查文档是否存在且属于当前用户
        var document = documentService.getById(id);
        if (document == null) {
            return R.error("文档不存在");
        }

        // 检查权限
        if (document.getUploadUserId() != null && !document.getUploadUserId().equals(userId)) {
            return R.error("无权限分析此文档");
        }

        // TODO: 这里应该启动实际的文档分析任务
        // 暂时返回成功响应，实际项目中应该：
        // 1. 更新文档状态为"分析中"
        // 2. 启动异步分析任务
        // 3. 返回任务ID或状态

        return R.success("分析任务已启动");
    }

    @Operation(summary = "获取文档解析结果", description = "获取文档的文本解析结果")
    @GetMapping("/{id}/parse-result")
    public R<FileParseResultVO> getParseResult(@PathVariable Long id) {
        FileParseResult parseResult = fileParseService.getParseResult(id);

        if (parseResult == null) {
            return R.error("解析结果不存在");
        }

        FileParseResultVO vo = new FileParseResultVO(
            parseResult.getId(),
            parseResult.getFileId(),
            parseResult.getParsedText(),
            parseResult.getStatus(),
            parseResult.getErrorMessage(),
            parseResult.getTextLength(),
            parseResult.getParseDuration(),
            parseResult.getCreateTime()
        );

        return R.success("获取解析结果成功", vo);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}