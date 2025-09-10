package com.example.kcl_community.entity;

import lombok.Data;

@Data
public class Programme {
    private Integer programmeId;
    private String name;

    private Faculty faculty;
}