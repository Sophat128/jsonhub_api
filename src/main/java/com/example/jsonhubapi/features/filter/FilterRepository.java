package com.example.jsonhubapi.features.filter;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@Mapper
public interface FilterRepository {
    @Select("""
            Select username from app_user
            """)
    List<String> getAllUsername();

    @Select("""
            Select project_id from project where is_public = true
            """)
    List<UUID> getAllPublicProject();
}
