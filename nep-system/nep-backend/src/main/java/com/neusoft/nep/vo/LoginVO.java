package com.neusoft.nep.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginVO {
    private Long id;
    private String token;
    private String name;
    private String role;
}
