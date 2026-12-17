package com.pxxy.activity.service;

import com.pxxy.activity.entity.Attachment;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件服务：上传、下载、导出
 *
 * @author pxxy
 */
public interface FileService {

    /**
     * 上传活动海报（单图片），返回访问路径
     */
    String uploadCover(MultipartFile file);

    /**
     * 上传活动附件（多文件），返回附件列表
     */
    List<Attachment> uploadAttachments(Long activityId, MultipartFile[] files);

    /**
     * 上传用户头像（单图片），返回访问路径
     */
    String uploadAvatar(MultipartFile file);

    /**
     * 查询某活动的附件列表
     */
    List<Attachment> listAttachments(Long activityId);

    /**
     * 下载附件（写入响应流）
     */
    void downloadAttachment(Long attachmentId, HttpServletResponse response);

    /**
     * 删除附件（仅管理员）
     */
    void deleteAttachment(Long attachmentId);

    /**
     * 导出报名名单为 Excel（写入响应流）
     */
    void exportSignupExcel(Long activityId, HttpServletResponse response);
}
