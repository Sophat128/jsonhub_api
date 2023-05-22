package com.example.jsonhubapi.features.filter;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface FilterService {
    List<?> findBy(String findBy);
}
