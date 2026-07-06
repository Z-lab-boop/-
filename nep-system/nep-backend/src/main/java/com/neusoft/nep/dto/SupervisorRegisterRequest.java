package com.neusoft.nep.dto;
import lombok.Data;
import javax.validation.constraints.NotBlank;
@Data
public class SupervisorRegisterRequest {
    @NotBlank(message = "手机号不能为空")
    private String phone;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    private Integer age;
    private String gender;
}
