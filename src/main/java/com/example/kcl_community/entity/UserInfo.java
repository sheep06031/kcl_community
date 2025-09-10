package com.example.kcl_community.entity;

import lombok.Data;

@Data
public class UserInfo {
    private Integer userId;
    private Programme programme;
    private Integer yearOfStudy;
    private String status;
}
