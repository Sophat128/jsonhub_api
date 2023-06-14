package com.example.jsonhubapi.features.user;

import com.example.jsonhubapi.model.response.ResponseUserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
@Mapper
public interface UserRepository {

    @Select("""
            select username from app_user where email = #{emailByUserID}
            """)
    String getUsernameByEmail(String emailByUserID);

    @Select("""
            SELECT full_name,username,email,profile_image,cover_image, created_date from app_user
            """)
    @Results(id = "infoMapping", value = {
            @Result(property = "fullName", column = "full_name"),
            @Result(property = "userName", column = "username"),
            @Result(property = "userEmail", column = "email"),
            @Result(property = "profileImages", column = "profile_image"),
            @Result(property = "coverImages", column = "cover_image"),
            @Result(property = "createdAt", column = "created_date"),
    })
    List<ResponseUserInfo> getInfo();

    @Select("""
            SELECT full_name,username,email,profile_image,cover_image,created_date from app_user where email = #{email}
            """)
    @Results(id = "infoProfile", value = {
            @Result(property = "fullName", column = "full_name"),
            @Result(property = "userName", column = "username"),
            @Result(property = "userEmail", column = "email"),
            @Result(property = "profileImages", column = "profile_image"),
            @Result(property = "coverImages", column = "cover_image"),
            @Result(property = "createdAt", column = "created_date"),
    })
    InfoProfile getCurrentUser(String email);

    @Select("""
            update app_user set full_name = #{fullName}, profile_image = #{profileImage}, cover_image = #{coverImage}, updated_date = #{updatedAt} where email = #{email}
            """)
    void updateUserInfo(String fullName, String profileImage, String coverImage, LocalDateTime updatedAt, String email);

    @Select("""
            update app_user set username = #{username} where email = #{email}
            """)
    void updateUsername(String username, String email);

    @Select("""
            select username from app_user
            """)
    List<String> findUsername();

    @Select("""
            update temp_otp set otp_code = #{otp} , expired_date = #{updateDate} where user_id = #{id}
            """)
    void updateCode(int otp, UUID id, LocalDateTime updateDate);

    @Select("""
            Select user_id from app_user where email = #{usernameOfCurrentUser}
            """)
    UUID getUserId(String usernameOfCurrentUser);

    @Select("""
            update app_user set profile_image = #{profileImages}, cover_image = #{coverImages}, updated_date = #{updatedAt} where email = #{usernameOfCurrentUser}
            """)
    void updateProfileAndCoverImage(String profileImages, String coverImages, LocalDateTime updatedAt, String usernameOfCurrentUser);

    @Select("""
            update app_user set full_name = #{fullName}, cover_image = #{coverImages}, updated_date = #{updatedAt} where email = #{usernameOfCurrentUser}
            """)
    void updateFullNameAndCoverImage(String fullName, String coverImages, LocalDateTime updatedAt, String usernameOfCurrentUser);

    @Select("""
            update app_user set full_name = #{fullName}, profile_image = #{profileImages}, updated_date = #{updatedAt} where email = #{usernameOfCurrentUser}
            """)
    void updateFullNameAndProfileImage(String fullName, String profileImages, LocalDateTime updatedAt, String usernameOfCurrentUser);
    @Select("""
            update app_user set cover_image = #{coverImages}, updated_date = #{updatedAt} where email = #{usernameOfCurrentUser}
            """)
    void updateCoverImage(String coverImages, LocalDateTime updatedAt, String usernameOfCurrentUser);
    @Select("""
            update app_user set full_name = #{fullName}, updated_date = #{updatedAt} where email = #{usernameOfCurrentUser}
            """)
    void updateFullName(String fullName, LocalDateTime updatedAt, String usernameOfCurrentUser);
    @Select("""
            update app_user set profile_image = #{profileImages}, updated_date = #{updatedAt} where email = #{usernameOfCurrentUser}
            """)
    void updateProfileImages(String profileImages, LocalDateTime updatedAt, String usernameOfCurrentUser);

    @Select("""
            SELECT username from app_user
            """)
    List<String> getListUsername();

    @Select("""
            Select project_id from project_user where user_id = #{currentId}
            """)
    List<UUID> getProjectIdById(UUID currentId);

    @Select("""
            Select user_id from project_user where project_id = #{projectId}
            """)
    List<UUID> getListUserId(UUID projectId);

    @Select("""
            SELECT project_id FROM project_user\s
            GROUP BY project_id\s
            HAVING COUNT(DISTINCT user_id) = 1;
            """)
    List<UUID> getPersonProjects();

    @Select("""
            SELECT project_id FROM project_user\s
            GROUP BY project_id\s
            HAVING COUNT(DISTINCT user_id) >= 2;
            """)
    List<UUID> getGroupProjects();
    @Select("""
            select user_id from app_user where email = #{usernameOfCurrentUser}
            """)
    UUID getCurrentId(String usernameOfCurrentUser);
}
