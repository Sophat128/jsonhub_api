package com.example.jsonhubapi.features.controller;

import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
@Mapper
public interface ControllerRepository{

    @Select("""
            insert into controller (controller_name,created_date,updated_date, user_id, project_id)
            values(#{c.controllerName},#{c.createdDate},#{c.updatedDate}, #{currentId}, #{projectId})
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
    Controller insertController(@Param("c") Controller controller, UUID currentId, Integer projectId);


    @Select("""
            Update controller set controller_name = #{controllerName}, updated_date = #{updatedDate} where controller_id = #{controllerId}
            """)
    void updateController(String controllerName, Integer controllerId, LocalDateTime updatedDate);

    @Select("""
            select user_id from app_user where user_email = #{usernameOfCurrentUser}
            """)
    UUID getCurrentId(String usernameOfCurrentUser);

    @Select("""
            delete from controller where user_id = #{currentId} AND controller_id = #{controllerId}
            """)
    void deleteController(Integer controllerId, UUID currentId);

    @Select("""
            Select controller_name from controller where user_id = #{currentId}
            """)
    List<String> getAll(UUID currentId);

    @Select("""
            select project_name from project where controller_id = #{controllerId}
            """)
    List<String> getListProjectName(Integer controllerId);

    @Select("""
            Select project_id from controller where controller_id = #{controllerId}
            """)
    Integer getProjectId(Integer controllerId);

    @Select("""
            Select user_id from project where project_id = #{projectId}
            """)
    UUID getOwnerId(Integer projectId);

    @Select("""
            Select project_name from project where project_name = #{projectName}
            """)
    List<String> getAllProject(String projectName);

    @Select("""
            Select controller_id from controller where controller_name = #{controllerName} AND user_id = #{currentId}
            """)
    Integer getControllerId(String controllerName, UUID currentId);

    @Select("""
            select end_point from endpoint where controller_id = #{controllerId}
            """)
    List<UUID> getEndpointURL(Integer controllerId);

    @Select("""
            Select project_id from controller where controller_id = #{controllerId}
            """)
    Integer getProjectIdByController(Integer controllerId);

    @Select("""
            Select group_roles from project_user where user_id = #{currentId} AND project_id = #{projectId}
            """)
    String getRoles(UUID currentId, Integer projectId);

}
