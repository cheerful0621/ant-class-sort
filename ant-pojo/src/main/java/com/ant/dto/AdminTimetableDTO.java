package com.ant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminTimetableDTO {
    private Long scheduleRecordId;
    private Long classId;
}
