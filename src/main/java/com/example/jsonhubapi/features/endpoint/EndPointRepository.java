package com.example.jsonhubapi.features.endpoint;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Mapper
@Repository
public interface EndPointRepository {

    @Select("""
        insert into endpoint(end_point, end_point_data,created_date,updated_date,mock_identify, user_id , controller_id) values (#{endpointName} ,CAST(#{data} AS JSON), #{createdDate}, #{updatedDate}, #{mockIdentify}, #{currentId} , #{controllerId})
        """)
//    @Results(
//            id = "endpointMapping", value = {
//            @Result(column = "endpointID", property = "end_point_id"),
//            @Result(column = "endpoint", property = "end_point"),
//            @Result(column = "endpointData", property = "end_point_data", typeHandler = JsonNodeHandler.class),
//            @Result(column = "mockIdentify", property = "mock_identify"),
//            @Result(column = "userId", property = "user_id"),
//            @Result(column = "projectId", property = "project_id")
//    }
//    )
    void insertData(UUID endpointName, String data, String mockIdentify, UUID currentId, Integer controllerId, LocalDateTime createdDate, LocalDateTime updatedDate);


    @Select("""
            select end_point_data from endpoint where end_point = #{endpoint}
            """)
    HashMap<String, Object> getDataEndPoint(UUID endpoint);

    @Select("""
            select user_id from app_user where user_email = #{usernameOfCurrentUser}
            """)
    UUID getCurrentId(String usernameOfCurrentUser);


    @Select("""
            select user_id from app_user where user_email = #{email}
            """)
    UUID getUserIdByEmail(String email);

    @Select("""
            select controller_name from controller where controller_id = #{controllerId}
            """)
    String getControllerName(Integer controllerId);

    @Select("""
            insert into customize_url (endpoint_data, username, controller_name, version,  data_json) values (#{endpointName}, #{currentUsername}, #{controllerName}, #{version}, #{jsonData})
            """)
    void insertUrl(UUID endpointName, String currentUsername, String controllerName,String version, String jsonData);

    @Select("""
            update customize_url set username = #{username} , controller_name = #{controllerName} where endpoint_data = #{endpointData}
            """)
    void editURL(UUID endpointData, String username, String controllerName);

    @Select("""
            select endpoint_data from customize_url where data_json = #{customize}
            """)
    UUID getDataCustom(String customize);

    @Select("""
            Select controller_id from controller where controller_name = #{controllerName}
            """)
    Integer getControllerIdByControllerName(String controllerName);

    @Select("""
            delete from endpoint where end_point = #{endpoint}
            """)
    void deleteEndPoint(UUID endpoint);

    @Select("""
            select end_point from endpoint where controller_id = #{findControllerId}
            """)
    List<UUID> getEndPointByController(Integer findControllerId);

    @Select("""
            select group_roles from project_user where user_id = #{currentId} AND project_id = #{findProjectId}
            """)
    String getUserRolesInGroup(UUID currentId, Integer findProjectId);

    @Select("""
            select sub_roles from project_user where user_id = #{currentId} AND project_id = #{findProjectId}
            """)
    String getSubRoles(UUID currentId, Integer findProjectId);

    @Select("""
            select user_id from project where project_id = #{projectId}
            """)
    UUID getOwnerId(Integer projectId);

    @Select("""
            select controller_name from controller
            """)
    List<String> getAllController();

    @Select("""
            update customize_url set data_json = #{customize1} where endpoint_data = '0252a91b-9f5f-4341-8291-cad24fdbd662'
            """)
    void Update(String customize1);

    @Select("""
            update endpoint set end_point_data = CAST(#{newData} AS JSON), updated_date = #{updatedDate} where end_point = #{endpoint_url}
            """)
    void updateEndpoint(UUID endpoint_url,String newData, LocalDateTime updatedDate);

    @Select("""
            Select controller_id from controller where controller_name = #{controllerName}
            """)
    Integer getControllerId(String controllerName);

    @Select("""
            Select project_id from controller where controller_id = #{controllerId}
            """)
    Integer getProjectIdByControllerName(Integer controllerId);
}
