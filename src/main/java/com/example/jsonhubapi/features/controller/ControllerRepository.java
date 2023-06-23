package com.example.jsonhubapi.features.controller;

import com.example.jsonhubapi.features.project.EndpointResponse;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
@Mapper
public interface ControllerRepository{

    @Select("""
            insert into controller (controller_name,created_date,updated_date, user_id, project_id,base_route)
            values(#{c.controllerName},#{c.createdDate},#{c.updatedDate}, #{currentId}, #{projectId},#{baseRoute})
            returning *
            """)

    @Results(id = "myController" , value = {
            @Result(property = "controllerId", column = "controller_id"),
            @Result(property = "controllerName", column = "controller_name"),
            @Result(property = "createdDate", column = "created_date"),
            @Result(property = "updatedDate", column = "updated_date"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "projectId", column = "project_id"),
    })
    Controller insertController(@Param("c") Controller controllerName, String baseRoute, UUID currentId, UUID projectId);


    @Select("""
            Update controller set controller_name = #{controllerName}, updated_date = #{updatedDate} where controller_id = #{controllerId}
            """)
    void updateController(String controllerName, UUID controllerId, LocalDateTime updatedDate);

    @Select("""
            select user_id from app_user where email = #{usernameOfCurrentUser}
            """)
    UUID getCurrentId(String usernameOfCurrentUser);

    @Select("""
            delete from controller where user_id = #{currentId} AND controller_id = #{controllerId}
            """)
    void deleteController(UUID controllerId, UUID currentId);

    @Select("""
            Select controller_name from controller where user_id = #{currentId} AND project_id =#{projectId}
            """)
    List<String> getAll(UUID currentId, UUID projectId);

    @Select("""
            Select project_id from controller where controller_id = #{controllerId}
            """)
    UUID getProjectId(UUID controllerId);

    @Select("""
            Select user_id from project_user where project_id = #{projectId} AND group_role = #{groupRole}
            """)
    UUID getOwnerId(UUID projectId,String groupRole);

    @Select("""
            Select project_name from project where project_id = #{projectId}
            """)
    List<String> getAllProject(UUID projectId);

    @Select("""
            Select controller_id from controller where controller_name = #{controllerName} AND user_id = #{currentId} AND project_id = #{projectId}
            """)
    UUID getControllerId(String controllerName,UUID projectId, UUID currentId);

    @Select("""
            select endpoint_url from endpoint where controller_id = #{controllerId}
            """)
    List<UUID> getEndpointURL(UUID controllerId);

    @Select("""
            Select project_id from controller where controller_id = #{controllerId}
            """)
    UUID getProjectIdByController(UUID controllerId);

    @Select("""
            Select group_role from project_user where user_id = #{currentId} AND project_id = #{projectId}
            """)
    String getRole(UUID currentId, UUID projectId);
    @Select("""
            Select sub_role from project_user where user_id = #{currentId} AND project_id = #{projectId}
            """)
    String getSubRole(UUID currentId, UUID projectId);

    @Select("""
            Select controller_name from controller where project_id = #{projectId}
            """)
    List<String> getControllerName(UUID projectId);

    @Select("""
            Select controller_id from controller where controller_name = #{s} AND project_id = #{projectId} AND user_id = #{currentId}
            """)
    List<UUID> getControllerAllId(String s, UUID projectId, UUID currentId);

    @Select("""
            Select endpoint_id from endpoint where controller_id = #{uuid}
            """)
    List<UUID> countEndpointController(UUID uuid);

    @Select("""
            Select project_name from project where project_id = #{projectId}
            """)
    String getProjectName(UUID projectId);

    @Select("""
            SELECT project.project_id
            FROM project
            INNER JOIN project_user ON project.project_id = project_user.project_id
            WHERE project.project_name = #{projectName} AND project_user.user_id = #{currentId}
            AND project_user.group_role = 'OWNER'
            """)
    UUID getProjectIdByName(String projectName, UUID currentId);

    @Select("""
            Select username from app_user where email = #{usernameOfCurrentUser}
            """)
    String getUsername(String usernameOfCurrentUser);

    @Select("""
            Select controller_name from controller where project_id = #{projectId} AND user_id = #{currentId}
            """)
    List<String> getControllerNameByProjectId(UUID projectId, UUID currentId);
    @Select("""
            Select controller_id from controller where project_id = #{projectId} AND user_id = #{currentId}
            """)
    List<UUID> getControllerIdByProjectId(UUID projectId, UUID currentId);

    @Select("""
            Select endpoint_id, method,response_body,request_body, header,mock_identify,path,created_date,updated_date from endpoint where controller_id = #{controllerId}
            """)
    @Results(id = "endpointMapping" , value = {
            @Result(property = "endpointId", column = "endpoint_id"),
            @Result(property = "httpMethod", column = "method"),
            @Result(property = "responseBody", column = "response_body"),
            @Result(property = "requestBody", column = "request_body"),
            @Result(property = "header", column = "header"),
            @Result(property = "mockIdentify", column = "mock_identify"),
            @Result(property = "route", column = "path"),
            @Result(property = "createdDate", column = "created_date"),
            @Result(property = "updatedDate", column = "updated_date"),
    })
    List<EndpointResponse> getListInfoEndpoint(UUID controllerId);

    @Select("""
            Select controller_id from controller where controller_name = #{controllerName} AND project_id = #{projectId}
            """)
    UUID getControllerID(String controllerName, UUID projectId);

    @Select("""
            Select controller_id from controller where project_id = #{projectId}
            """)
    List<UUID> getAllControllerId(UUID projectId);
    @Select("""
            Select endpoint_id,method,response_body,request_body,header,path,mock_identify,created_date from endpoint
            where controller_id = #{controllerId}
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
    List<ResponseListAndInfoEndpoint> getListEndpoint(UUID uuid);

    @Select("""
            Select controller_id from controller where project_id = #{projectId} AND controller_name = #{controllerName}
            """)
    UUID getControllerIdByProjectIdAndControllerName(UUID projectId, String controllerName);

    @Select("""
            Select controller_name from controller where project_id = #{projectId}
            """)
    List<String> getAllControllerName(UUID projectId);

    @Select("""
            Select project_id from project_user where user_id = #{currentId} AND group_role = 'OWNER'
            """)
    List<UUID> getAllProjectOfCurrentUser(UUID currentId);

    @Select("""
            Select project_id from project_user where user_id = #{currentId}
            """)
    List<UUID> getAllProjectOfCurrentId(UUID currentId);

}
