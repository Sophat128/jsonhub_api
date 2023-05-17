package com.example.jsonhubapi.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseMessages<T>{
    T payload;
    LocalDateTime date;
    boolean status;
}
