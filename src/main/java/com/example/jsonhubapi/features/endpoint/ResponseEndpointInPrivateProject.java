package com.example.jsonhubapi.features.endpoint;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseEndpointInPrivateProject {
    private String requestURL;
    private String requestURLWithApikey;
    private String requestURLWithToken;
}
