package com.example.jsonhubapi.features.group;

import com.example.jsonhubapi.model.response.ResponseProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@Mapper
public interface GroupRepository {

    @Select("""
            select user_id from app_user where user_email = #{usernameOfCurrentUser}
            """)
    UUID getCurrentId(String usernameOfCurrentUser);

    @Select("""
            insert into project (project_name, api_key, user_id) values (#{projectName}, #{apiKey},#{currentId})
            """)
    @Results(id = "projectMapping", value = {
            @Result(column = "project_id" , property = "projectId"),
            @Result(column = "project_name" , property = "projectName"),
            @Result(column = "api_key" , property = "apiKey"),
            @Result(column = "user_id" , property = "userId"),
    })
    void addProjectName(String projectName,String apiKey, UUID currentId);

    @Select("""
            insert into project_user (user_id, project_id, group_roles, sub_roles)
            VALUES (#{userId},#{projectId},'USER','VIEW_ONLY')
            """)
    void addUserToProject(UUID userId, Integer projectId);

    @Select("""
            select user_email from app_user where user_id = #{userId}
            """)
    String getEmailByUserID(UUID userId);

//    @Select("""
//            select project_name from project where project_id = #{projectId}
//            """)
//    String getProjectId(Integer projectId);

    @Select("""
            select group_roles from project_user where user_id = #{currentId} AND project_id = #{findProjectId}
            """)
    String getUserRolesInGroup(UUID currentId, Integer findProjectId);

    @Select("""
            select project_name from project where user_id = #{currentId}
            """)
    List<String> getProjectNameofCurrentUser(UUID currentId);

    @Select("""
            update project set api_key = #{newApiKey} where project_name = #{projectName} AND user_id = #{currentId}
            """)
    void updateApiKey(String projectName, UUID currentId,String newApiKey);

    @Select("""
            delete from project where project_name = #{projectName} AND user_id = #{currentId}
            """)
    void deleteProject(String projectName, UUID currentId);

    @Select("""
            select project_name,api_key from project where user_id = #{currentId}
            """)
    @Results(
            id = "myProject", value = {
            @Result(column = "project_name", property = "projectName"),
            @Result(column = "api_key", property = "apiKey")
    }
    )
    List<ResponseProject> getAllProjectOfUser(UUID currentId);

    @Select("""
            select user_id from project where project_name = #{projectName}
            """)
    UUID getOwnerId(String projectName);

    @Select("""
            select project_name from project
            """)
    List<String> getAllProject();

    @Select("""
            select project_id from project
            """)
    List<Integer> getAllProjectId();

    @Select("""
            select project_id from project where project_name = #{projectName}
            """)
    String getProjectIdViaProjectName(String projectName);

    @Select("""
            SELECT project_name from project where is_public = true
            """)
    List<String> publicProjects();

    @Select("""
            SELECT project_name from project where user_id = #{currentId}
            """)
    List<String> privateProjects(UUID currentId);


    @Select("""
            update project set is_public = #{isPublic} where project_id = #{projectId} AND user_id = #{currentId}
            """)
    void changePrivacy(Integer projectId, Boolean isPublic, UUID currentId);

    @Select("""
            SELECT project_name from project where api_key = #{apiKey}
            """)
    String getProjectNameViaApiKey(String apiKey);

    @Select("""
            Select bearer_token from token_tb where user_id = #{ownerProjectId}
            """)
    String getToken(UUID ownerProjectId);

    @Select("""
            Select project_id from project where user_id = #{currentId}
            """)
    List<Integer> getProjectId(UUID currentId);


    @Select("""
            Select user_id from project_user where project_id = #{id}
            """)
    List<UUID> getUserId(Integer id);

    @Select("""
            SELECT project_id FROM project_user\s
            GROUP BY project_id\s
            HAVING COUNT(DISTINCT user_id) >= 2;
            """)
    List<Integer> getGroupProjects();

    @Select("""
            SELECT project_id FROM project_user\s
            GROUP BY project_id\s
            HAVING COUNT(DISTINCT user_id) = 1;
            """)
    List<Integer> getPersonProjects();

    @Select("""
            SELECT project_name from project where project_id = #{num}
            """)
    List<String> getNameProjects(Integer num);


    @Select("""
            select api_key from project where project_name = #{projectName}
            """)
    String getApikey(String projectName);

    @Select("""
            select project_id from project where project_name = #{projectName}
            """)
    int getProjectIdToFavourite(String projectName);

    @Select("""
            insert into favourite(user_id,project_id) values (#{currentId},#{projectId})
            """)
    void isFavourite(UUID currentId, int projectId);

    @Select("""
            Select is_favourite from favourite where user_id = #{currentId} AND project_id =#{projectId}
            """)
    boolean checkFavourite(UUID currentId, int projectId);

    @Select("""
            update favourite set is_favourite = false where user_id = #{currentId} AND project_id = #{projectId}
            """)
    void removeFavourite(UUID currentId, int projectId);

    @Select("""
            Select project_id from favourite where project_id = #{projectId} AND user_id = #{currentId}
            """)
    Integer isExist(int projectId, UUID currentId);

    @Select("""
            update favourite set is_favourite = true where user_id = #{currentId} AND project_id = #{projectId}
            """)
    void setFavouriteBack(UUID currentId, int projectId);

    @Select("""
            Select project_name from project where project_id = #{projectId}
            """)
    String getProjectNameByProjectId(Integer projectId);


    @Select("""
            Select controller_name from controller where user_id = #{currentId} AND project_id = #{id}
            """)
    List<String> getAllController(UUID currentId, Integer id);

    @Select("""
            Select project_id from project where user_id = #{currentId}
            """)
    List<Integer> getAllProjectIdByCurrentId(UUID currentId);
}
