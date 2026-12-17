package com.pxxy.activity.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 报名名单导出模型（EasyExcel 使用）
 *
 * @author pxxy
 */
@Data
@ColumnWidth(20)
public class SignupExportVO {

    @ExcelProperty("序号")
    private Integer index;

    @ExcelProperty("活动标题")
    @ColumnWidth(30)
    private String activityTitle;

    @ExcelProperty("活动地点")
    @ColumnWidth(25)
    private String activityLocation;

    @ExcelProperty("分类")
    private String categoryName;

    @ExcelProperty("学号/用户名")
    private String username;

    @ExcelProperty("姓名/昵称")
    private String nickname;

    @ExcelProperty("报名状态")
    private String statusText;

    @ExcelProperty("报名时间")
    @ColumnWidth(25)
    private String createTime;
}
