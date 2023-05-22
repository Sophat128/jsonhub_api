package com.example.jsonhubapi.features.file;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@Mapper
public interface FileRepository {

    @Select("""
            update app_user set profile_image = #{fileName} where user_id = #{currentId}
            """)
    void insertProfile(String fileName, UUID currentId);

    @Select("""
            Select user_id from app_user where email = #{usernameOfCurrentUser}
            """)
    UUID getCurrentId(String usernameOfCurrentUser);

    @Select("""
            update app_user set cover_image = #{fileName} where user_id = #{currentId}
            """)
    void insertCover(String fileName, UUID currentId);

    @Select("""
            update app_user set profile_image = null where user_id = #{currentId} AND profile_image = #{fileName}
            """)
    void deleteProfileImage(String fileName, UUID currentId);


    @Select("""
            update app_user set cover_image = null where user_id = #{currentId} AND cover_image = #{fileName}
            """)
    void deleteCoverImage(String fileName, UUID currentId);
}
