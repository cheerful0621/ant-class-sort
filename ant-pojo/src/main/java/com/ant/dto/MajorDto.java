package com.ant.dto;

import lombok.Data;

@Data
public class MajorDto {
    private Integer id;

    private String major_name;

    private String major_code;

    private int college_id;

    private int study_duration;

    private String description;

}
