package com.ant.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "管理员登录响应数据")
public class AdminLoginVO {

    @ApiModelProperty("员工ID")
    private Integer empId;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("用户类型: 1-管理员 2-院系管理员 3-教师 4-学生")
    private Integer userType;

    @ApiModelProperty("角色中文名称")
    private String roleName;

    @ApiModelProperty("JWT令牌")
    private String token;
}
