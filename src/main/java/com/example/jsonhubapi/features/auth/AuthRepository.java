package com.example.jsonhubapi.features.auth;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@Mapper
public interface AuthRepository {


    @Select("""
            SELECT user_id from token_tb where user_id = #{userId}
            """)
    UUID getUserId(UUID userId);

    @Select("""
            insert into token_tb (bearer_token, user_id) values (#{token}, #{userId})
            """)
    void insertToken(String token, UUID userId);

    @Select("""
            DELETE from token_tb where user_id = #{findUserId}
            """)
    void removeUserId(UUID findUserId);
}
