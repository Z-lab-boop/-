package com.neusoft.nep.dto;
import lombok.Data;
import javax.validation.constraints.NotBlank;
@Data
public class LoginRequest {
    private String phone;
    private String workCode;
    @NotBlank(message = "密码不能为空")
    private String password;
}
