package com.example.demo2.entity;

import lombok.Data; // 必须补上这一行
import java.io.Serializable;

@Data // 现在这一行就不会报红了
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String username;
    private String password;
    private Integer status;
    private Integer role;
}