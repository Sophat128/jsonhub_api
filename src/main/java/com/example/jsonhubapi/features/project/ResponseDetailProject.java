package com.example.jsonhubapi.features.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseDetailProject {
    private ProjectInfo projectInfo;
    private Integer countEndPoint;
    private Integer countController;
    private Integer countMember;
//    private HashMap<UUID, ResponseUser> userData;
    private List<ResponseUser> userData;

}
