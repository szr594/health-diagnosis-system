package com.health.diagnosis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录请求参数。
 */
@Data
public class LoginDTO {

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    @Size(max = 20, message = "用户名不能超过 20 个字符")
    private String username;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    @Size(max = 72, message = "密码不能超过 72 个字符")
    private String password;
}
