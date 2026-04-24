package com.ant.dto;
import lombok.Data;

@Data
public class ClassroomAlterDto {
    private Integer id;
    private String classroom_name;
    private Integer classroom_type;
    private Integer status;
    private Integer capacity;
}