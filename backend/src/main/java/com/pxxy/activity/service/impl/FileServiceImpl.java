package com.pxxy.activity.service.impl;

import com.alibaba.excel.EasyExcel;
import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.entity.Activity;
import com.pxxy.activity.entity.Attachment;
import com.pxxy.activity.excel.SignupExportVO;
import com.pxxy.activity.exception.BusinessException;
import com.pxxy.activity.mapper.ActivityMapper;
import com.pxxy.activity.mapper.AttachmentMapper;
import com.pxxy.activity.mapper.SignupMapper;
import com.pxxy.activity.mapper.UserMapper;
import com.pxxy.activity.service.FileService;
import com.pxxy.activity.util.FileUtil;
import com.pxxy.activity.util.UserContext;
import com.pxxy.activity.vo.SignupVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件服务实现
 *
 * @author pxxy
 */
@Service
public class FileServiceImpl implements FileService {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private FileUtil fileUtil;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private AttachmentMapper attachmentMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SignupMapper signupMapper;

    @Override
    public String uploadCover(MultipartFile file) {
        return fileUtil.saveImage(file, "cover");
    }

    @Override
    public List<Attachment> uploadAttachments(Long activityId, MultipartFile[] files) {
        if (activityId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "活动ID不能为空");
        }
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        if (files == null || files.length == 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "请选择要上传的附件");
        }
        Long userId = UserContext.getUserId();
        List<Attachment> result = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            String url = fileUtil.saveDocument(file, "attachment");
            Attachment attachment = new Attachment();
            attachment.setActivityId(activityId);
            attachment.setName(file.getOriginalFilename());
            attachment.setUrl(url);
            attachment.setSize(file.getSize());
            attachment.setUploadUser(userId);
            attachmentMapper.insert(attachment);
            result.add(attachment);
        }
        return result;
    }

    @Override
    public String uploadAvatar(MultipartFile file) {
        String url = fileUtil.saveImage(file, "avatar");
        Long userId = UserContext.getUserId();
        userMapper.updateAvatar(userId, url);
        return url;
    }

    @Override
    public List<Attachment> listAttachments(Long activityId) {
        return attachmentMapper.listByActivityId(activityId);
    }

    @Override
    public void downloadAttachment(Long attachmentId, HttpServletResponse response) {
        Attachment attachment = attachmentMapper.findById(attachmentId);
        if (attachment == null) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        // 通过文件访问路径读取磁盘文件并写出
        java.io.File file = new java.io.File(
                fileUtil.resolvePath(attachment.getUrl()));
        if (!file.exists()) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        try {
            response.setContentType("application/octet-stream");
            String encodedName = URLEncoder.encode(attachment.getName(), StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedName);
            java.nio.file.Files.copy(file.toPath(), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (IOException e) {
            throw new BusinessException(ResultCode.ERROR.getCode(), "文件下载失败：" + e.getMessage());
        }
    }

    @Override
    public void deleteAttachment(Long attachmentId) {
        Attachment attachment = attachmentMapper.findById(attachmentId);
        if (attachment == null) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        fileUtil.delete(attachment.getUrl());
        attachmentMapper.deleteById(attachmentId);
    }

    @Override
    public void exportSignupExcel(Long activityId, HttpServletResponse response) {
        List<SignupVO> signups = signupMapper.listByActivityId(activityId);
        List<SignupExportVO> exportList = new ArrayList<>();
        int index = 1;
        for (SignupVO s : signups) {
            SignupExportVO vo = new SignupExportVO();
            vo.setIndex(index++);
            vo.setActivityTitle(s.getActivityTitle());
            vo.setActivityLocation(s.getActivityLocation());
            vo.setCategoryName(s.getCategoryName());
            vo.setUsername(s.getUsername());
            vo.setNickname(s.getNickname());
            vo.setStatusText(statusToText(s.getStatus()));
            vo.setCreateTime(s.getCreateTime() == null ? "" : s.getCreateTime().format(DATETIME_FORMATTER));
            exportList.add(vo);
        }
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("报名名单_" + activityId, StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), SignupExportVO.class)
                    .sheet("报名名单")
                    .doWrite(exportList);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.ERROR.getCode(), "导出失败：" + e.getMessage());
        }
    }

    private String statusToText(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已取消";
            case 3: return "已拒绝";
            default: return String.valueOf(status);
        }
    }
}
