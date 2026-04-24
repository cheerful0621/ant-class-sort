package com.ant.dto;

import com.ant.entity.Classes;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SortClassDTO {
    private String raskName;
    private String classTime;
    private Long collegesId;
    private Long majorId;
    private List<Classes> classes;
}
