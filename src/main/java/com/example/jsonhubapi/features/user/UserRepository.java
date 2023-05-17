package com.example.jsonhubapi.features.user;

import com.example.jsonhubapi.model.request.MyUserRequest;
import com.example.jsonhubapi.model.response.ResponseUserInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
@Mapper
public interface UserRepository {
    @Select("""
            insert into app_user (user_username,user_email,user_password,created_at, updated_at)
            values (#{u.username},#{u.email},#{u.password}, #{u.created_at}, #{u.updated_at})
            returning *
            """)
    @Results(id = "userMapping", value = {
            @Result(property = "userId", column = "user_id"),
            @Result(property = "username", column = "user_username"),
            @Result(property = "userEmail", column = "user_email"),
            @Result(property = "userPassword", column = "user_password"),
            @Result(property = "profileImages", column = "profile_images"),
            @Result(property = "coverImages", column = "cover_images"),
            @Result(property = "created_at", column = "created_at"),
            @Result(property = "updated_at", column = "updated_at"),
    })
    MyUser insertUser(@Param("u") MyUserRequest myUserRequest);

    @Select("""
            SELECT * FROM app_user
            WHERE user_email = #{username} \s
            """)
    @ResultMap("userMapping")
    MyUser findUserByEmail(String username);



    @Select("""
            SELECT user_id FROM app_user WHERE user_email = #{usernameOfCurrentUser}
            """)
    UUID getId(String usernameOfCurrentUser);

    @Select("""
            SELECT user_email FROM app_user WHERE user_email = #{loginUsername}
            """)
    String getUserName(String loginUsername);


    @Select("""
            Update app_user
            set user_password =#{password} where user_email = #{myUsername}
            """)
    void forgetPassword(String myUsername,String password);


    @Select("""
            Select user_email from app_user
            """)
    List<String> getEmailRepo();

    @Select("""
            SELECT * FROM app_user
            WHERE user_username = #{username} \s
            """)
    @ResultMap("userMapping")
    MyUser findUsernameByEmail(String username);


    @Select("""
            Update app_user
            set has_verified = true where user_email = #{email}
            """)
    void isVerify(String email);

    @Select("""
            select user_username from app_user where user_email = #{emailByUserID}
            """)
    String getUsernameByEmail(String emailByUserID);

    @Select("""
            SELECT full_name,user_username,user_email,profile_images,cover_images,created_at from app_user
            """)
    @Results(id = "infoMapping", value = {
            @Result(property = "fullName", column = "full_name"),
            @Result(property = "userName", column = "user_username"),
            @Result(property = "userEmail", column = "user_email"),
            @Result(property = "profileImages", column = "profile_images"),
            @Result(property = "coverImages", column = "cover_images"),
            @Result(property = "created_at", column = "created_at"),
    })
    List<ResponseUserInfo> getInfo();

    @Select("""
            SELECT full_name,user_username,user_email,profile_images,cover_images,created_at from app_user where user_email = #{email}
            """)
    @ResultMap("infoMapping")
    ResponseUserInfo getCurrentUser(String email);

    @Select("""
            update app_user set full_name = #{fullName}, profile_images = #{profileImages}, cover_images = #{coverImages}, updated_at = #{updated_at} where user_email = #{email}
            """)
    void updateUserInfo(String fullName, String profileImages, String coverImages, LocalDateTime updated_at, String email);

    @Select("""
            update app_user set user_username = #{username} where user_email = #{email}
            """)
    void updateUsername(String username, String email);

    @Select("""
            select user_username from app_user
            """)
    List<String> findUsername();

    @Select("""
            insert into user_role (user_id) values (#{userId})
            """)
    void insertRole(UUID userId);

    @Select("""
            insert into temp_otp(otp_code,expired_date,user_id) values (#{otpCode},#{expiredDate},#{userId})
            """)
    void sendOtp(int otpCode, UUID userId, LocalDateTime expiredDate);

    @Select("""
            Select expired_date from temp_otp where otp_code = #{otp}
            """)
    LocalDateTime getExpireDate(int otp);

    @Select("""
            update temp_otp set otp_code = #{otp} , expired_date = #{updateDate} where user_id = #{id}
            """)
    void updateCode(int otp, UUID id, LocalDateTime updateDate);

    @Select("""
            Select user_id from app_user where user_email = #{email}
            """)
    UUID getUserId(String email);
}
