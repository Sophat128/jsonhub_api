package com.example.jsonhubapi.features.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseProjectInfo {
    private ProjectInfo projectInfo;
    private Integer urlEndpoint;
}
