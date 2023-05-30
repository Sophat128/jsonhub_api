package com.example.jsonhubapi.features.predefindendpoint.tripPredefined.model;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JsonModel {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String id;
    Object data;
}
