package com.ant.entity;


import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Colleges {
    private Long id;
    private String collegeName;
    private String dean;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
