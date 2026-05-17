package com.example.onlineexam.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * Excel 用户导入行 DTO，映射批量导入表格中的单行数据。
 */
@Data
public class ExcelUserRow {
    @ExcelProperty("用户姓名")
    private String name;

    @ExcelProperty("用户名")
    private String username;

    @ExcelProperty("默认密码")
    private String password;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("班级ID")
    private Long classId;

    // 角色列固定在第7列（索引6）
    @ExcelProperty(value = "用户角色（\"超级管理员\"、\"教师\"、\"普通用户\"）", index = 6)
    private String roleName;
}
