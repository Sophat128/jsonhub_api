package com.example.jsonhubapi.features.endpoint;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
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
        insert into endpoint(endpoint_url,request_body,header,response_body,created_date,updated_date,mock_identify,method, created_by, controller_id,path) values (#{endpointName},CAST(#{data} AS JSON),CAST('{\"Content-type\": \"Application/Json\"}' AS JSONB) ,CAST(#{responseBody} AS JSON), #{createdDate}, #{updatedDate}, #{mockIdentify},#{httpMethod}, #{currentId}, #{controllerId},#{route})
        """)
    void methodGET(String httpMethod, UUID endpointName, String data, String responseBody, String mockIdentify, UUID currentId, UUID controllerId, LocalDateTime createdDate, LocalDateTime updatedDate, String route);


    @Select("""
            SELECT response_body
            FROM endpoint e
            JOIN controller c ON e.controller_id = c.controller_id
            WHERE CONCAT(c.base_route, '/', e.path) = #{route}
            """)
    HashMap<String, Object> getDataEndPoint(String route);

    @Select("""
            select user_id from app_user where email = #{usernameOfCurrentUser}
            """)
    UUID getCurrentId(String usernameOfCurrentUser);

    @Select("""
            delete from endpoint where endpoint_id = #{endpointId}
            """)
    void deleteEndPoint(UUID endpointId);

    @Select("""
            SELECT group_role from project_user where user_id = #{currentId} AND project_id = #{projectId}
            """)
    String getUserRolesInGroup(UUID currentId, UUID projectId);

    @Select("""
            SELECT sub_role from project_user where user_id = #{currentId} AND project_id = #{projectId}
            """)
    String getSubRoles(UUID currentId, UUID projectId);

    @Select("""
            update endpoint set request_body = CAST(#{newData} AS JSON),response_body = CAST(#{newData} AS JSON), updated_date = #{updatedDate} where endpoint_id = #{endpointId}
            """)
    void updateEndpoint(UUID endpointId,String newData, LocalDateTime updatedDate);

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

    @Select("""
        insert into endpoint (endpoint_url,response_body,request_body,header,created_date,updated_date,mock_identify,method, created_by, controller_id,path) values (#{endpointName},CAST(#{data} AS JSON),CAST(#{data} AS JSON),CAST('{\"Content-type\": \"Application/Json\"}' AS JSONB), #{createdDate}, #{updatedDate}, #{mockIdentify},#{httpMethod}, #{currentId}, #{controllerId},#{route})
        """)
    void methodPOST(String httpMethod, UUID endpointName, String data, String mockIdentify, UUID currentId, UUID controllerId, LocalDateTime createdDate, LocalDateTime updatedDate, String route);

    @Select("""
            update endpoint set response_body = CAST(#{myJson} AS JSON) WHERE endpoint_url = #{endpoint}
            """)
    void postData(UUID endpoint, String myJson);

    @Select("""
            SELECT request_body
            FROM endpoint e
            JOIN controller c ON e.controller_id = c.controller_id
            WHERE CONCAT(c.base_route, '/', e.path) = #{route}
            """)
    HashMap<String, Object> getRequestBody(String route);

    @Select("""
            SELECT method
            FROM endpoint e
            JOIN controller c ON e.controller_id = c.controller_id
            WHERE CONCAT(c.base_route, '/', e.path) = #{route}
            """)
    String getAuthenticationMethod(String route);

    @Select("""
        insert into endpoint (endpoint_url,request_body,header,response_body,created_date,updated_date,mock_identify,method,created_by,controller_id,path) values (#{endpointName},CAST(#{data} AS JSON),CAST('{\"Content-type\": \"Application/Json\"}' AS JSONB),CAST(#{responseBody} AS JSON),#{createdDate},#{updatedDate},#{mockIdentify},#{httpMethod},#{currentId},#{controllerId},#{route})
        """)
    void methodDELETE(String httpMethod, UUID endpointName, String data, String responseBody, String mockIdentify, UUID currentId, UUID controllerId, LocalDateTime createdDate, LocalDateTime updatedDate, String route);

    @Select("""
        insert into endpoint (endpoint_url,response_body,request_body,header,created_date,updated_date,mock_identify,method, created_by, controller_id,path) values (#{endpointName},CAST(#{data} AS JSON) ,CAST(#{data} AS JSON),CAST('{\"Content-type\": \"Application/Json\"}' AS JSONB), #{createdDate}, #{updatedDate}, #{mockIdentify},#{httpMethod}, #{currentId}, #{controllerId},#{route})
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
            Select controller_id from endpoint where endpoint_id = #{endpointId}
            """)
    UUID getControllerID(UUID endpointId);

    @Select("""
            Select endpoint_id from endpoint where endpoint_id = #{endpointId}
            """)
    UUID getEndPoint(UUID endpointId);

    @Select("""
            update endpoint set request_body = CAST(#{myJson} AS JSON), response_body = CAST(#{responseBody} AS JSON), updated_date = #{updatedDate} where endpoint_id = #{endpoint}
            """)
    void updateEndpointMethodDELETE(UUID endpoint,String responseBody, String myJson, LocalDateTime updatedDate);

    @Select("""
            Select controller_id from controller where project_id = #{projectId}
            """)
    List<UUID> getAllControllerId(UUID projectId);

    @Select("""
            Select endpoint_id,method,response_body,request_body,header,path,mock_identify,created_date from endpoint
            where controller_id = #{controllerId} AND method = #{method}
            """)
    @Results(id = "endpointMap", value = {
            @Result(property = "endpointId", column = "endpoint_id"),
            @Result(property = "method", column = "method"),
            @Result(property = "responseBody", column = "response_body"),
            @Result(property = "requestBody", column = "request_body"),
            @Result(property = "mockIdentify", column = "mock_identify"),
            @Result(property = "route", column = "path"),
            @Result(property = "header", column = "header"),
            @Result(property = "createdDate", column = "created_date"),
    })
    List<ResponseListAndInfoEndpoint> getListEndpointAndInfo(UUID controllerId, String method);

    @Select("""
            Select controller_id from controller where user_id = #{currentId} AND project_id = #{projectId}
            """)
    List<UUID> getAllController(UUID currentId, UUID projectId);

    @Select("""
            Select user_id from project_user where project_id = #{projectId} AND group_role = 'OWNER'
            """)
    UUID getOwnerId(UUID projectId);

    @Select("""
            Select method from endpoint where endpoint_id = #{endpoint}
            """)
    String getAuthenticationMethodById(UUID endpoint);

    @Select("""
            Select method from endpoint where path = #{path}
            """)
    String getAuthenticationMethodByPath(String path);
    @Select("""
            Select user_id from project_user where project_id = #{projectId} AND group_role = 'OWNER'
            """)
    UUID getOwnerIdByProject(UUID projectId);
    @Select("""
        SELECT controller_id
        FROM endpoint
        WHERE endpoint_id = #{endpointId} AND path = #{path}
    """)
    UUID getControllerIdByEndpointId(UUID endpointId,String path);

    @Select("""
            Select path from endpoint where controller_id = #{controllerID}
            """)
    List<String> getAllPath(UUID controllerID);

    @Select("""
            Select is_public from project where project_id = #{projectId}
            """)
    Boolean getPrivacy(UUID projectId);

    @Select("""
            SELECT is_public
            FROM project
            WHERE project_name = #{projectName} AND project_id IN (
                SELECT project_id
                FROM project_user
                WHERE user_id = (
                    SELECT user_id
                    FROM app_user
                    WHERE username = #{username}
                )
            )   \s
            """)
    boolean isPublic(String projectName, String username);

    @Select("""
            SELECT api_key
            FROM project
            WHERE project_name = #{projectName} AND project_id IN (
                SELECT project_id
                FROM project_user
                WHERE user_id = (
                    SELECT user_id
                    FROM app_user
                    WHERE username = #{username}
                )
            )   \s
            """)
    String getApikey(String projectName, String username);

    @Select("""
            SELECT authentication_method
            FROM project
            WHERE project_name = #{projectName} AND project_id IN (
                SELECT project_id
                FROM project_user
                WHERE user_id = (
                    SELECT user_id
                    FROM app_user
                    WHERE username = #{username}
                )
            )   \s
            """)
    String getAuthenticationMethods(String projectName, String username);
}
