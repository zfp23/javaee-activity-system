package com.pxxy.activity.controller;

import com.pxxy.activity.annotation.RequireRole;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.entity.Attachment;
import com.pxxy.activity.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 文件接口：上传（海报/附件/头像）、下载、导出
 *
 * @author pxxy
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Autowired
    private FileService fileService;

    /**
     * 上传活动海报（单图片），返回访问路径
     */
    @PostMapping("/cover")
    @RequireRole(1)
    public Result<Map<String, String>> uploadCover(@RequestParam("file") MultipartFile file) {
        String url = fileService.uploadCover(file);
        return Result.success(Map.of("url", url));
    }

    /**
     * 上传活动附件（多文件），返回附件列表
     */
    @PostMapping("/attachment/{activityId}")
    @RequireRole(1)
    public Result<List<Attachment>> uploadAttachment(@PathVariable Long activityId,
                                                     @RequestParam("files") MultipartFile[] files) {
        return Result.success(fileService.uploadAttachments(activityId, files));
    }

    /**
     * 上传用户头像（单图片），返回访问路径
     */
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = fileService.uploadAvatar(file);
        return Result.success(Map.of("url", url));
    }

    /**
     * 查询某活动的附件列表
     */
    @GetMapping("/attachment/list/{activityId}")
    public Result<List<Attachment>> listAttachments(@PathVariable Long activityId) {
        return Result.success(fileService.listAttachments(activityId));
    }

    /**
     * 下载附件
     */
    @GetMapping("/attachment/download/{attachmentId}")
    public void downloadAttachment(@PathVariable Long attachmentId, HttpServletResponse response) {
        fileService.downloadAttachment(attachmentId, response);
    }

    /**
     * 删除附件（仅管理员）
     */
    @DeleteMapping("/attachment/{attachmentId}")
    @RequireRole(1)
    public Result<Void> deleteAttachment(@PathVariable Long attachmentId) {
        fileService.deleteAttachment(attachmentId);
        return Result.success();
    }

    /**
     * 导出报名名单 Excel（仅管理员）
     */
    @GetMapping("/export/signup/{activityId}")
    @RequireRole(1)
    public void exportSignup(@PathVariable Long activityId, HttpServletResponse response) {
        fileService.exportSignupExcel(activityId, response);
    }
}
