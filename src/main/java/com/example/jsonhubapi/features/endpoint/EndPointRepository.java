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
                INSERT INTO endpoint(endpoint_url, method, response_body, header, mock_identify, path, created_date, updated_date, controller_id, created_by)\s
                VALUES (#{endpointName} ,#{httpMethod},CAST(#{responseBody} AS JSON),'{"Content-Type": "application/json"}',#{mockIdentify},#{route},#{createdDate}, #{updatedDate},#{controllerId},#{currentId})
            """)
    void methodGET(String httpMethod, UUID endpointName, String responseBody, String mockIdentify, UUID currentId, UUID controllerId, LocalDateTime createdDate, LocalDateTime updatedDate, String route);


    @Select("""
            select response_body from endpoint where endpoint_url = #{endpoint}
            """)
    HashMap<String, Object> getDataEndPoint(UUID endpoint);

    @Select("""
            select user_id from app_user where email = #{usernameOfCurrentUser}
            """)
    UUID getCurrentId(String usernameOfCurrentUser);

    @Select("""
            select controller_name from controller where controller_id = #{controllerId}
            """)
    List<String> getControllerName(UUID controllerId);

    @Select("""
            Select controller_id from controller where controller_name = #{controllerName}
            """)
    Integer getControllerIdByControllerName(String controllerName);

    @Select("""
            delete from endpoint where endpoint_url = #{endpoint}
            """)
    void deleteEndPoint(UUID endpoint);

    @Select("""
            select endpoint_url from endpoint where controller_id = #{findControllerId}
            """)
    List<UUID> getEndPointByController(Integer findControllerId);

    @Select("""
            select group_roles from project_user where user_id = #{currentId} AND project_id = #{findProjectId}
            """)
    String getUserRolesInGroup(UUID currentId, UUID findProjectId);

    @Select("""
            select sub_roles from project_user where user_id = #{currentId} AND project_id = #{findProjectId}
            """)
    String getSubRoles(UUID currentId, UUID findProjectId);

    @Select("""
            select controller_name from controller
            """)
    List<String> getAllController();

    @Select("""
            update endpoint set request_body = CAST(#{newData} AS JSON), updated_date = #{updatedDate} where endpoint_url = #{endpoint_url}
            """)
    void updateEndpoint(UUID endpoint_url,String newData, LocalDateTime updatedDate);

    @Select("""
            Select controller_id from controller where controller_name = #{controllerName}
            """)
    UUID getControllerId(String controllerName);

    @Select("""
            Select project_id from controller where controller_id = #{controllerId}
            """)
    UUID getProjectIdByControllerId(UUID controllerId);

    @Select("""
            SELECT response_body
            FROM endpoint e
            JOIN controller c ON e.controller_id = c.controller_id
            WHERE CONCAT(c.base_route, '/', e.path) = #{route}
            """)
    Object getData(String route);

    @Select("""
            Update endpoint set path = #{newPath} where path = #{path}
            """)
    void editURL(String path, String newPath);

    @Select("""
            Select path from endpoint where controller_id = #{controllerId}
            """)
    List<String> getPath(UUID controllerId);

//    @Select("""
//        insert into endpoint (endpoint_url,request_body,created_date,updated_date,mock_identify,method, created_by, controller_id,path) values (#{endpointName} ,CAST(#{data} AS JSON), #{createdDate}, #{updatedDate}, #{mockIdentify},#{httpMethod}, #{currentId}, #{controllerId},#{route})
//        """)
//    void methodPOST(String httpMethod, UUID endpointName, String data, String mockIdentify, UUID currentId, UUID controllerId, LocalDateTime createdDate, LocalDateTime updatedDate, String route);
@Select("""
                INSERT INTO endpoint(endpoint_url, method, response_body, header, mock_identify, path, created_date, updated_date, controller_id, created_by)\s
                VALUES (#{endpointName} ,#{httpMethod},CAST(#{responseBody} AS JSON),'{"Content-Type": "application/json"}',#{mockIdentify},#{route},#{createdDate}, #{updatedDate},#{controllerId},#{currentId})
            """)
void methodPOST(String httpMethod, UUID endpointName, String responseBody, String mockIdentify, UUID currentId, UUID controllerId, LocalDateTime createdDate, LocalDateTime updatedDate, String route);

    @Select("""
            update endpoint set response_body = CAST(#{myJson} AS JSON) WHERE endpoint_url = #{endpoint}
            """)
    void postData(UUID endpoint, String myJson);

    @Select("""
            select request_body from endpoint where endpoint_url = #{endpoint}
            """)
    HashMap<String, Object> getRequestBody(UUID endpoint);

    @Select("""
            Select method from endpoint where endpoint_url = #{endpoint}
            """)
    String getAuthenticationMethod(UUID endpoint);

    @Select("""
        insert into endpoint (endpoint_url,request_body,response_body,created_date,updated_date,mock_identify,method,created_by,controller_id,path) values (#{endpointName},CAST(#{data} AS JSON),CAST(#{responseBody} AS JSON),#{createdDate},#{updatedDate},#{mockIdentify},#{httpMethod},#{currentId},#{controllerId},#{route})
        """)
    void methodDELETE(String httpMethod, UUID endpointName, String data, String responseBody, String mockIdentify, UUID currentId, UUID controllerId, LocalDateTime createdDate, LocalDateTime updatedDate, String route);

    @Select("""
        insert into endpoint (endpoint_url,request_body,created_date,updated_date,mock_identify,method, created_by, controller_id,path) values (#{endpointName} ,CAST(#{data} AS JSON), #{createdDate}, #{updatedDate}, #{mockIdentify},#{httpMethod}, #{currentId}, #{controllerId},#{route})
        """)
    void methodUPDATE(String httpMethod, UUID endpointName, String data, String mockIdentify, UUID currentId, UUID controllerId, LocalDateTime createdDate, LocalDateTime updatedDate, String route);

    @Select("""
            SELECT endpoint_url
            FROM endpoint e
            JOIN controller c ON e.controller_id = c.controller_id
            WHERE CONCAT(c.base_route, '/', e.path) = #{route}
            """)
    UUID getEndpointURL(String route);

    @Select("""
            Select base_route from controller where controller_id = #{controllerId}
            """)
    String getBaseRoute(UUID controllerId);

    @Select("""
            Select endpoint_id from endpoint where endpoint_id = #{endpointId}
            """)
    UUID getEndPoint(UUID endpointId);

    @Select("""
            Select controller_id from endpoint where endpoint_id = #{endpointId}
            """)
    UUID getControllerID(UUID endpointId);
}
