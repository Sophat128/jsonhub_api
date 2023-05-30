package com.example.jsonhubapi.features.gmail;

import com.example.jsonhubapi.features.user.MyUser;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@Mapper
public interface GmailRepository {

    @Select("""
            insert into app_user (username,email,password,created_date,updated_date,is_verify)
            values (#{u.myUserName},#{u.email},#{u.password}, #{u.createdAt}, #{u.updatedAt},true)
            returning *
            """)
    @Results(id = "userMapping", value = {
            @Result(property = "userId", column = "user_id"),
            @Result(property = "myUserName", column = "username"),
            @Result(property = "userEmail", column = "email"),
            @Result(property = "userPassword", column = "password"),
            @Result(property = "profileImages", column = "profile_image"),
            @Result(property = "coverImages", column = "cover_image"),
            @Result(property = "createdAt", column = "created_date"),
            @Result(property = "updatedAt", column = "updated_date"),
    })
    MyUser insertUser(@Param("u") UserRequestGmail userRequestGmail);

    @Select("""
            SELECT * FROM app_user
            WHERE email = #{username} \s
            """)
    @ResultMap("userMapping")
    MyUser findUserByEmail(String email);

    @Select("""
            SELECT * FROM app_user
            WHERE username = #{username} \s
            """)
    @ResultMap("userMapping")
    MyUser findUsernameByEmail(String myUserName);

    @Select("""
            SELECT role_name
            FROM role
            JOIN user_role ON role.role_id = user_role.role_id
            WHERE user_role.user_id = #{userId};    
            """)
    String getUserRoleByUserId(UUID userId);

    @Select("""
            update app_user set email = #{u.email}, is_verify = true where email = #{u.email} returning *
            """)
    @ResultMap("userMapping")
    MyUser updateUser(@Param("u") UserRequestGmail userRequestGmail);

    @Select("""
            SELECT email FROM app_user WHERE email = #{loginUsername}
            """)
    String getUserName(String loginUsername);

    @Select("""
            SELECT user_id FROM app_user WHERE email = #{usernameOfCurrentUser}
            """)
    UUID getId(String equalsUsername);

    @Select("""
            Update app_user set profile_image = #{a.profileImage} where email = #{a.email}
            """)
    void updateUserInfo(@Param("a") AuthenticationGmailRequest authenticationGmailRequest);

}
