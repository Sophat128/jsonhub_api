package com.example.jsonhubapi.features.project;

import com.example.jsonhubapi.model.response.ResponseProject;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
@Mapper
public interface ProjectRepository {

    @Select("""
            select user_id from app_user where email = #{usernameOfCurrentUser}
            """)
    UUID getCurrentId(String usernameOfCurrentUser);

    @Select("""
            insert into project(project_id,project_name,is_public,created_date, updated_date) values (#{projectId}, #{projectName}, #{isPublic},#{createdDate},#{updatedDate})
            returning *
            """)
    @Results(id = "projectMapping", value = {
            @Result(column = "project_id", property = "projectId"),
            @Result(column = "project_name", property = "projectName"),
            @Result(column = "is_public", property = "isPublic"),
            @Result(column = "created_date", property = "createdDate"),
            @Result(column = "updated_date", property = "updatedDate"),
            @Result(column = "authentication_method", property = "authenticationMethod"),
            @Result(column = "api_key", property = "apiKey"),
    })
    ResponseProjectCreated addProjectName(UUID projectId, String projectName, Boolean isPublic, LocalDateTime createdDate, LocalDateTime updatedDate);

    @Select("""
            insert into project_user (user_id, project_id, group_role, sub_role,accepted_date)
            VALUES (#{userId},#{projectId},'USER','VIEWER',#{acceptedDate})
            """)
    void addUserToProject(UUID userId, UUID projectId, LocalDateTime acceptedDate);

    @Select("""
            select group_role from project_user where user_id = #{currentId} AND project_id = #{findProjectId}
            """)
    String getUserRolesInGroup(UUID currentId, UUID findProjectId);

    @Select("""
            select project_name from project where project_id = #{projectId}
            """)
    List<String> getProjectNameofCurrentUser(UUID projectId);

    @Select("""
            UPDATE project
            SET api_key = #{newApiKey}
            FROM project_user
            WHERE project.project_id = project_user.project_id
              AND project.project_name = #{projectName}
              AND project_user.user_id = #{currentId};
            """)
    void updateApiKey(String projectName, UUID currentId, String newApiKey);

    @Select("""
            delete from project where project_name = #{projectName}
            """)
    void deleteProject(String projectName);

    @Select("""
            select project_name,api_key,created_date,is_public,updated_date from project where project_id = #{projectId}
            """)
    @Results(
            id = "myProject", value = {
            @Result(column = "project_name", property = "projectName"),
            @Result(column = "created_date", property = "createdDate"),
            @Result(column = "is_public", property = "isPublic"),
            @Result(column = "updated_date", property = "updatedDate"),
            @Result(column = "api_key", property = "apiKey")
    }
    )
    List<ResponseProject> getAllProjectOfUser(UUID projectId);

    @Select("""
            select user_id from project_user where project_id = #{projectId} AND group_role = #{groupRole}
            """)
    List<UUID> getOwnerId(UUID projectId, String groupRole);

    @Select("""
            select project_name from project
            """)
    List<String> getAllProject();

    @Select("""
            select project_id from project_user Where group_role = 'OWNER'
            """)
    List<UUID> getAllProjectId();

    @Select("""
            SELECT project.project_id
            FROM project
            JOIN project_user ON project.project_id = project_user.project_id
            WHERE project.project_name = #{projectName}
            AND project_user.user_id = #{currentId}
            AND project_user.group_role = #{owner}
            """)
    UUID getProjectIdViaProjectName(@Param("projectName") String projectName, @Param("currentId") UUID currentId, @Param("owner") String owner);


    @Select("""
            SELECT project_name from project where is_public = true
            """)
    List<String> publicProjects();

    @Select("""
            Select project_id from project_user where user_id = #{currentId} AND group_role = #{groupRole}
            """)
    List<UUID> getProjectId(UUID currentId, String groupRole);


    @Select("""
            Select user_id from project_user where project_id = #{id}
            """)
    List<UUID> getUserId(UUID id);


    @Select("""
            SELECT project_name from project where project_id = #{num}
            """)
    List<String> getNameProjects(UUID num);

    @Select("""
            select project_id from project where project_name = #{projectName}
            """)
    UUID getProjectIdToFavourite(String projectName);

    @Select("""
            insert into favourite(user_id,project_id) values (#{currentId},#{projectId})
            """)
    void isFavorite(UUID currentId, UUID projectId);

    @Select("""
            delete from favourite where user_id = #{currentId} AND project_id = #{projectId}
            """)
    void removeFavorite(UUID currentId, UUID projectId);

    @Select("""
            Select project_id from favourite where project_id = #{projectId} AND user_id = #{currentId}
            """)
    UUID isExist(UUID projectId, UUID currentId);

    @Select("""
            Select controller_id from controller where user_id = #{currentId} AND project_id = #{id}
            """)
    List<UUID> getAllController(UUID currentId, UUID id);

    @Select("""
            Select project_id from project_user where user_id = #{currentId} AND group_role = 'OWNER'
            """)
    List<UUID> getAllProjectIdByCurrentId(UUID currentId);

    @Select("""
            insert into project(project_id,project_name,is_public,authentication_method,created_date, updated_date) values (#{projectId}, #{projectName}, #{isPublic},#{authenticationMethod},#{createdDate},#{updatedDate})
            returning *
            """)
    @ResultMap("projectMapping")
    ResponseProjectCreated addProjectNameWithToken(UUID projectId, String projectName, Boolean isPublic, String authenticationMethod, LocalDateTime createdDate, LocalDateTime updatedDate);

    @Select("""
            insert into project(project_id,project_name,is_public,authentication_method,api_key,created_date, updated_date) values (#{projectId},#{projectName}, #{isPublic},#{authenticationMethod},#{apiKey},#{createdDate},#{updatedDate})
            returning *
            """)
    @ResultMap("projectMapping")
    ResponseProjectCreated addProjectNameWithApiKey(UUID projectId, String projectName, Boolean isPublic, String authenticationMethod, String apiKey, LocalDateTime createdDate, LocalDateTime updatedDate);

    @Select("""
            update project set api_key = null, is_public = true, authentication_method = null where project_id = #{projectId}
            """)
    void updateProject(UUID projectId);

    @Select("""
            update project set api_key = null, is_public = false, authentication_method = #{authenticationMethod} where project_id = #{projectId}
            """)
    void updateProjectToPrivateWithToken(UUID projectId, String authenticationMethod);

    @Select("""
            update project set api_key = #{apiKey}, is_public = false, authentication_method = #{authenticationMethod} where project_id = #{projectId}
            """)
    void updateProjectToPrivateWithApiKey(UUID projectId, String authenticationMethod, String apiKey);

    @Select("""
            SELECT user_id from project_user where project_id = #{projectId}
            """)
    List<UUID> getMemberId(UUID projectId);

    @Select("""
            Select project_id from project_user where user_id = #{currentId}
            """)
    List<UUID> getProjectIdById(UUID currentId);


    @Select("""
            Select project_id from project where project_name = #{projectName}
            """)
    List<UUID> getProjectIdByProjectName(String projectName);

    @Select("""
            Select user_id from project_user where project_id = #{projectId} AND group_role = #{owner}
            """)
    UUID getOwnerIdOfProject(UUID projectId, String owner);

    @Select("""
            Select project_id from project_user where user_id = #{currentId} AND group_role = #{owner}
            """)
    List<UUID> getProjectIdByOwner(UUID currentId, String owner);

    @Select("""
            Insert into project_user(user_id,project_id,group_role,sub_role,accepted_date) values(#{currentId},#{projectId},#{groupRole},#{subRole},#{acceptedDate})
             """)
    void insertIntoProjectUser(UUID currentId, UUID projectId, String groupRole, String subRole, LocalDateTime acceptedDate);

    @Select("""
            SELECT controller_id from controller where project_id = #{id}
            """)
    List<UUID> getControllerFromProjectId(UUID id);

    @Select("""
            Select endpoint_url from endpoint where controller_id = #{id}
            """)
    List<UUID> getAllEndpointOfEachController(UUID id);

    @Select("""
            Select project_name from project where project_id =#{id} AND is_public = #{b}
            """)
    List<String> getPrivateProject(UUID id, boolean b);

    @Select("""
            Select user_id from project_user where project_id = #{id} AND group_role = #{owner}
            """)
    List<UUID> getListOwnerIdOfProject(UUID id, String owner);

    @Select("""
            SELECT app_user.profile_image, app_user.username, project_user.group_role, project_user.sub_role
            FROM app_user
            INNER JOIN project_user ON app_user.user_id = project_user.user_id
            WHERE app_user.user_id = #{id} AND project_user.project_id = #{projectId};
            """)
    @Results(id = "userMap", value = {
            @Result(property = "username", column = "username"),
            @Result(property = "imagePath", column = "profile_image"),
            @Result(property = "groupRole", column = "group_role"),
            @Result(property = "subRole", column = "sub_role"),
    })
    List<ResponseUser> getDataUser(UUID id, UUID projectId);

    @Select("""
            Select project_name,is_public,created_date,updated_date from project where project_id = #{uuid}
            """)
    @Results(id = "projectMap", value = {
            @Result(property = "projectName", column = "project_name"),
            @Result(property = "isPublic", column = "is_public"),
            @Result(property = "createdDate", column = "created_date"),
            @Result(property = "updatedDate", column = "updated_date"),
    })
    List<ProjectInfo> getProjectInfo(UUID uuid);

    @Select("""
            Select project_name,is_public,created_date,updated_date from project where project_id = #{projectId}
            """)
    @Results(id = "mapperProject", value = {
            @Result(property = "projectName", column = "project_name"),
            @Result(property = "isPublic", column = "is_public"),
            @Result(property = "createdDate", column = "created_date"),
            @Result(property = "updatedDate", column = "updated_date"),
    })
    ProjectInfo getSpecificProjectInfo(UUID projectId);

    @Select("""
            SELECT project_id from favourite where user_id = #{currentId}
            """)
    List<UUID> getFavoriteProject(UUID currentId);

    @Select("""
            Update project_user set sub_role = #{roleUser} where user_id =#{userId} AND project_id = #{projectId}
            """)
    void modifyUserRole(UUID userId, String roleUser, UUID projectId);

    @Select("""
                SELECT project_id
                FROM project_user
                WHERE group_role = 'OWNER'
                  AND project_id IN (SELECT project_id FROM project)
                  AND user_id = #{currentId}
                ORDER BY project_id ASC \s
            """)
    List<UUID> getAllProjectIdForInfo(UUID currentId);

    @Select("""
            SELECT project.is_public
            FROM project
            INNER JOIN project_user ON project.project_id = project_user.project_id
            WHERE project_user.user_id = #{currentId}
              AND project.project_name = #{projectName};
            """)
    Boolean checkPublic(UUID currentId, String projectName);

    @Select("""
            SELECT project.authentication_method
            FROM project
            INNER JOIN project_user ON project.project_id = project_user.project_id
            WHERE project_user.user_id = #{currentId}
              AND project.project_name = #{projectName};
            """)
    String authenticationMethod(UUID currentId, String projectName);

    @Select("""
            SELECT project_id
            FROM project_user
            WHERE group_role = 'OWNER'
              AND project_id IN (SELECT project_id FROM project WHERE is_public = #{b})
            ORDER BY project_id ASC""")
    List<UUID> getAllInfoProjectUserView(boolean b);

    @Select("""
            Select controller_name from controller where controller_id = #{uuid}
            """)
    List<String> getControllerName(UUID uuid);

    @Select("""
            Select endpoint_id from endpoint where controller_id = #{uuid}
            """)
    List<UUID> getCountUrlOfEachController(UUID uuid);

    @Select("""
            SELECT project.project_name \s
            FROM project \s
            INNER JOIN project_user ON project.project_id = project_user.project_id \s
            WHERE project_user.user_id = #{currentId} AND project_user.group_role = #{owner}
            """)
    List<String> getProjectName(UUID currentId, String owner);

    @Select("""
            Update project set project_name = #{newProjectName}, updated_date = #{updatedDate} where project_id = #{projectId}
            """)
    void updateProjectName(String newProjectName, UUID projectId, LocalDateTime updatedDate);

    @Select("""
            Select method, path, mock_identify from endpoint where controller_id = #{id}
            """)
    @Results(id = "endpointMap", value = {
            @Result(property = "httpMethod", column = "method"),
            @Result(property = "route", column = "path"),
            @Result(property = "mockIdentify", column = "mock_identify"),
    })
    List<EndpointResponse> getRequestURL(UUID id);

    @Select("""
            Select method, path, mock_identify from endpoint where controller_id = #{id} AND method = #{method}
            """)
    @ResultMap("endpointMap")
    List<EndpointResponse> getRequestURLWithMethod(UUID id, String method);

    @Select("""
            SELECT p.project_id
            FROM project_user pu
            INNER JOIN project p ON pu.project_id = p.project_id
            WHERE p.project_name = #{projectName} AND pu.user_id = #{currentId};
                        
            """)
    List<UUID> getProjectIdByProjectNameAndCurrentId(String projectName, UUID currentId);

    @Select("""
            select project_id from project where project_name = #{projectName}
            """)
    List<UUID> getProjectIdByNameofProject(String projectName);

    @Select("""
            insert into project_user (user_id, project_id, group_role, sub_role,accepted_date)
            VALUES (#{userId},#{projectId},'USER',#{subRole},#{acceptedDate})
            """)
    void addUserToProjectManually(UUID userId, UUID projectId, String subRole, LocalDateTime acceptedDate);

    @Select("""
            SELECT p.api_key, p.project_id
            FROM project p
            INNER JOIN project_user pu ON pu.project_id = p.project_id
            WHERE p.project_id = #{projectId}
            AND pu.user_id = #{currentId}
            """)
    @Results(id = "apiKeyMap", value = {
            @Result(property = "apiKey", column = "api_key"),
            @Result(property = "projectId", column = "project_id"),
    })
    ResponseProjectCreation getSpecific(@Param("projectId") UUID projectId, @Param("currentId") UUID currentId);

    @Select("""
            Select user_id from app_user where is_verify = true;
            """)
    List<UUID> getAllUser();

    @Select("""
            Select group_role from project_user where user_id = #{currentId} AND project_id = #{projectId}
            """)
    String getGroupRole(UUID currentId, UUID projectId);

    @Select("""
            Select is_public from project where project_id = #{projectId}
            """)
    Boolean getPrivacy(UUID projectId);

//        @Select("""
//            DELETE FROM project_user
//            WHERE project_id = #{projectId}
//              AND user_id = #{userId};
//            """)
//    void removeUser(UUID projectId, UUID userId);
    @Select("""
            DELETE FROM project_user
                                      WHERE project_id = #{projectId}
                                        AND user_id IN (SELECT user_id FROM app_user WHERE username = #{username});
                """)
    void removeUser(UUID projectId, String username);

    @Select("""
            Select user_id from project_user where project_id = #{projectId}
            """)
    List<UUID> getListUserId(UUID projectId);

    @Select("""
            Select user_id from app_user where username = #{username}
            """)
    UUID getUserIdByUsername(String username);

    @Select("""
                SELECT project_id
                FROM project
                WHERE is_public = true
                  AND project_id IN (SELECT project_id FROM project_user WHERE group_role = 'OWNER' AND user_id = #{currentId})
                ORDER BY project_id ASC;
            """)
    List<UUID> getAllProjectIdForInfoForUser(UUID userId);

    @Select("""
            SELECT project_id
                FROM project
                WHERE is_public = false
                  AND project_id IN (SELECT project_id FROM project_user WHERE group_role = 'OWNER' AND user_id = #{currentId})
                ORDER BY project_id ASC;
            """)
    List<UUID> getPrivateProjectByUsername(UUID userId);

    @Select("""
            Select project_id from project_user where user_id = #{currentId}
            """)
    List<UUID> getGroupProjectIdById(UUID currentId);

    @Select("""
            Select sub_role from project_user where user_id = #{currentId} AND project_id = #{projectId}
            """)
    String getSubRole(UUID currentId, UUID projectId);

    @Select("""
            SELECT project.project_name
            FROM project
            INNER JOIN project_user ON project.project_id = project_user.project_id
            WHERE project_user.user_id =  #{currentId}
            """)
    List<String> getAllProjectName(UUID currentId);

    @Select("""
            Select project_name from project where project_id = #{projectId}
            """)
    String getProjectNameByProjectId(UUID projectId);

    @Select("""
             SELECT au.username
             FROM app_user au
             WHERE au.user_id IN (
                 SELECT user_id
                 FROM project_user
                 WHERE project_id = #{projectId}
             );
             
            """)
    List<String> getAllUsernameByProjectId(UUID projectId);

    @Select("""
            Select api_key from project where project_id = #{projectId}
            """)
    String getApikey(UUID projectId);

    @Select("""
            SELECT p.project_id
            FROM project_user pu
            INNER JOIN project p ON pu.project_id = p.project_id
            WHERE pu.user_id = #{currentId};    
            """)
    List<UUID> getAllProjectIds(UUID currentId);

    @Select("""
            Select project_id from project_user where user_id = #{currentId}
            """)
    List<UUID> getAllProjectIdByUserId(UUID currentId);

    @Select("""
            Select authentication_method from project where project_id = #{projectId}
            """)
    String getAuthenticationMethod(UUID projectId);

    @Select("""
        SELECT p.project_id
        FROM project p
        INNER JOIN project_user pu ON pu.project_id = p.project_id
        WHERE p.project_name = #{projectName} AND pu.user_id = #{currentId}
        """)

    UUID getProjectIdByProjectNameAndUser(String projectName, UUID currentId);

    @Select("""
            Select project_id from project_user where user_id = #{ownerId}
            """)
    List<UUID> getAllProjectIdByOwerID(UUID ownerId);
}
