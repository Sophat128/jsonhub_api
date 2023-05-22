package com.example.jsonhubapi.features.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MergedObject {
    private ResponseProjectInfo projectInfo;
    private ResponseUser userInfo;
}

