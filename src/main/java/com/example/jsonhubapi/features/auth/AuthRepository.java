package com.example.jsonhubapi.features.auth;

import com.example.jsonhubapi.features.user.MyUser;
import com.example.jsonhubapi.model.request.MyUserRequest;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
@Mapper
public interface AuthRepository {


    @Select("""
            SELECT role_name
            FROM role
            JOIN user_role ON role.role_id = user_role.role_id
            WHERE user_role.user_id = #{userId};
                        
            """)
    String getUserRoleByUserId (UUID userId);

    @Select("""
            insert into app_user (full_name,username,email,password,created_date,updated_date)
            values (#{u.fullName},#{u.myUserName},LOWER(#{u.email}),#{u.password}, #{u.createdAt}, #{u.updatedAt})
            returning *
            """)
    @Results(id = "userMapping", value = {
            @Result(property = "fullName", column = "full_name"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "myUserName", column = "username"),
            @Result(property = "userEmail", column = "email"),
            @Result(property = "userPassword", column = "password"),
            @Result(property = "profileImages", column = "profile_image"),
            @Result(property = "coverImages", column = "cover_image"),
            @Result(property = "createdAt", column = "created_date"),
            @Result(property = "updatedAt", column = "updated_date"),
    })
    MyUser insertUser(@Param("u") MyUserRequest myUserRequest);

    @Select("""
            SELECT * FROM app_user
            WHERE email = #{username} \s
            """)
    @ResultMap("userMapping")
    MyUser findUserByEmail(String username);



    @Select("""
            SELECT user_id FROM app_user WHERE email = #{usernameOfCurrentUser}
            """)
    UUID getId(String usernameOfCurrentUser);

    @Select("""
            SELECT email FROM app_user WHERE email = #{loginUsername}
            """)
    String getUserName(String loginUsername);


    @Select("""
            Update app_user
            set password =#{password} where email = #{myUsername}
            """)
    void forgetPassword(String myUsername,String password);


    @Select("""
            Select email from app_user
            """)
    List<String> getEmailRepo();

    @Select("""
            SELECT * FROM app_user
            WHERE username = #{username} \s
            """)
    @ResultMap("userMapping")
    MyUser findUsernameByEmail(String username);


    @Select("""
            Update app_user
            set is_verify = true where email = #{email}
            """)
    void isVerify(String email);

    @Select("""
            insert into temp_otp(otp_code,expired_date,user_id) values (#{otpCode},#{expiredDate},#{userId})
            """)
    void sendOtp(String otpCode, UUID userId, LocalDateTime expiredDate);

    @Select("""
            Select expired_date from temp_otp where otp_code = #{otp}
            """)
    LocalDateTime getExpireDate(String otp);

    @Select("""
            Select email from app_user
            """)
    List<String> getEmail();

    @Select("""
            Select password from app_user where email = #{email}
            """)
    String getCurrentPassword(String email);

    @Select("""
             update app_user set password = #{newPassword} where email = #{email}
            """)
    void changePassword(String newPassword, String email);

    @Select("""
            Select is_verify from app_user where email = #{email}
            """)
    Boolean gotVerified(String email);
}
