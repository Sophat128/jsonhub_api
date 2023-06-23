package com.example.jsonhubapi.features.project;

import com.example.jsonhubapi.email.EmailService;
import com.example.jsonhubapi.model.response.ResponseMessages;
import com.example.jsonhubapi.model.response.ResponseProject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
@Slf4j
public class ProjectController {

    private final ProjectService projectService;
    private final EmailService emailService;

    public ProjectController(ProjectService projectService, EmailService emailService) {
        this.projectService = projectService;
        this.emailService = emailService;
    }

    //Create Project for Endpoint (-Roles-OWNER)
    @PostMapping("/projects")
    @Operation(summary = "create project")
    public ResponseEntity<ResponseMessages<ResponseProjectCreated>> createProjects(@RequestParam String projectName,
                                                                   @RequestParam(defaultValue = "true") Boolean isPublic,
                                                                   @RequestParam(required = false) AuthenticationMethod authenticationMethod){
        ResponseMessages<ResponseProjectCreated> responseProjectCreation = new ResponseMessages<>();
        responseProjectCreation.setDate(LocalDateTime.now());
        responseProjectCreation.setStatus(true);
        responseProjectCreation.setPayload(projectService.addProjectName(projectName,isPublic,authenticationMethod));
        return ResponseEntity.ok().body(responseProjectCreation);
    }

    //Get Apikey (specific project)
    @GetMapping("/projects/apikey/{projectId}")
    @Operation(summary = "getting apikey (specific project)")
    public ResponseEntity<ResponseMessages<ResponseProjectCreation>> getApikey(@PathVariable UUID projectId){
        ResponseMessages<ResponseProjectCreation> response = new ResponseMessages<>();
        response.setDate(LocalDateTime.now());
        response.setStatus(true);
        response.setPayload(projectService.getSpecificApikey(projectId));
        return ResponseEntity.ok().body(response);
    }

    //Get ProjectName by ProjectId
    @GetMapping("/project-name/{projectId}")
    @Operation(summary = "getting project name")
    public ResponseEntity<ResponseMessages<String>> getProjectName(@PathVariable UUID projectId){
        ResponseMessages<String> response = new ResponseMessages<>();
        response.setDate(LocalDateTime.now());
        response.setStatus(true);
        response.setPayload(projectService.getProjectNameByProjectId(projectId));
        return ResponseEntity.ok().body(response);
    }

    //Update Project (By-OWNER)
    @PutMapping("/projects/{projectId}")
    @Operation(summary = "update project `OWNER AND EDITOR`")
    public ResponseEntity<ResponseMessages<String>> updateProject(@PathVariable UUID projectId,
                                                                  @RequestParam String newProjectName){
        ResponseMessages<String> responseProjectCreation = new ResponseMessages<>();
        responseProjectCreation.setDate(LocalDateTime.now());
        responseProjectCreation.setStatus(true);
        responseProjectCreation.setPayload(projectService.updateProject(projectId,newProjectName));
        return ResponseEntity.ok().body(responseProjectCreation);
    }

    //Getting personal projects
    @GetMapping("/personal-projects")
    @Operation(summary = "get personal project of current user")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> personalProjects(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getPersonalProjects());
        return ResponseEntity.ok().body(responses);
    }

    //Getting personal projects
    @GetMapping("/group-projects")
    @Operation(summary = "get group project of current project")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> groupProjects(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getGroupProjects());
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByDate/groupProject")
    @Operation(summary = "sort group project by date")
    public ResponseEntity<?> sortGroupProjectByDate(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortGroupProjectByDate());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByName/groupProject")
    @Operation(summary = "sort group project by name")
    public ResponseEntity<?> sortGroupProjectByName(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortGroupProjectByName());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }


    //Get all controller in each project
    @GetMapping("/list-controller")
    @Operation(summary = "get all controller of owner project")
    public ResponseEntity<ResponseMessages<List<ResponseProjectAndControllerInfo>>> allController(){
        ResponseMessages<List<ResponseProjectAndControllerInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getAllController());
        return ResponseEntity.ok().body(responses);
    }

    //Add Project to Favourite
    @PostMapping("/favourite-projects")
    @Operation(summary = "favourite projects")
    public ResponseEntity<ResponseMessages<String>> favourite(@RequestParam UUID projectId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setStatus(true);
        responses.setDate(LocalDateTime.now());
        responses.setPayload(projectService.isFavorite(projectId));
        return ResponseEntity.ok().body(responses);
    }

    //Get Member Role in Project
    @GetMapping("/projects/role/{projectId}")
    @Operation(summary = "get member role")
    public ResponseEntity<?> getProjectId(@PathVariable UUID projectId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setStatus(true);
        responses.setDate(LocalDateTime.now());
        responses.setPayload(projectService.getMemberRoleInProject(projectId));
        return ResponseEntity.ok().body(responses);
    }

    //Update Api-Key
    @PutMapping("/apikey/{projectName}")
    @Operation(summary = "update apikey")
    public ResponseEntity<?> updateApiKey(@PathVariable String projectName,
                                          @RequestParam String newApiKey){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setStatus(true);
        responses.setDate(LocalDateTime.now());
        responses.setPayload(projectService.updateApiKey(projectName, newApiKey));
        return ResponseEntity.ok().body(responses);
    }

    //Get All Project of User
    @GetMapping("/projects")
    @Operation(summary = "getting all project of owner")
    public ResponseEntity<ResponseMessages<List<ResponseProject>>> getAllProject(){
        ResponseMessages<List<ResponseProject>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.getAllProjectOfUser());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByName/myProject")
    @Operation(summary = "sort myProject by name")
    public ResponseEntity<?> sortMyProjectByName(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortMyProjectByName());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByDate/myProject")
    @Operation(summary = "sort myProject by date")
    public ResponseEntity<?> sortMyProjectByDate(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortMyProjectByDate());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }
    //Remove user from project
//    @DeleteMapping("/remove-member/{projectId}")
//    @Operation(summary = "remove member from project")
//    public ResponseEntity<ResponseMessages<String>> removeMember(@PathVariable UUID projectId,
//                                                                 @RequestParam UUID userId){
//        ResponseMessages<String> responses = new ResponseMessages<>();
//        responses.setPayload(projectService.removeMember(projectId,userId));
//        responses.setDate(LocalDateTime.now());
//        responses.setStatus(true);
//        return ResponseEntity.ok().body(responses);
//    }

    //Get ApiKey
    @GetMapping("/get-apikey/{projectId}")
    @Operation(summary = "getting apikey")
    public ResponseEntity<?> apikey(@PathVariable UUID projectId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setPayload(projectService.getApiKey(projectId));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    @DeleteMapping("/remove-member/{projectId}")
    @Operation(summary = "remove member from project")
    public ResponseEntity<ResponseMessages<String>> removeMember(@PathVariable UUID projectId,
                                                                 @RequestParam String username){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setPayload(projectService.removeMember(projectId,username));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Get All Public Project of User
    @GetMapping("/public/projects")
    @Operation(summary = "getting all public projects")
    public ResponseEntity<?> publicProject(){
        return ResponseEntity.ok().body(projectService.publicProjects());
    }


    //Get All Public Project of other user
    @GetMapping("/public/projects/{username}")
    @Operation(summary = "getting all other user public projects")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> publicProjectOfUser(@PathVariable String username){
        ResponseMessages<List<ResponseInfo>> response = new ResponseMessages<>();
        response.setStatus(true);
        response.setDate(LocalDateTime.now());
        response.setPayload(projectService.getPublicOfOtherUser(username));
        return ResponseEntity.ok().body(response);
    }

    //Get Size private project of other user
    @GetMapping("/private/projects/{username}")
    @Operation(summary = "getting size of other user private projects")
    public ResponseEntity<ResponseMessages<Integer>> privateProjectOfUser(@PathVariable String username){
        ResponseMessages<Integer> response = new ResponseMessages<>();
        Integer size = projectService.getPrivateProjectSize(username);
        if(size <= 0){
            throw new IllegalArgumentException("Private project is empty.");
        }
        response.setStatus(true);
        response.setDate(LocalDateTime.now());
        response.setPayload(size);
        return ResponseEntity.ok().body(response);
    }


    //Get All private Project of Owner
    @GetMapping("/private/projects")
    @Operation(summary = "getting private of current user")
    public ResponseEntity<?> privateProject(){
        return ResponseEntity.ok().body(projectService.privateProjects());
    }

    //Change Privacy Project
    @PutMapping("/privacy/{projectId}")
    @Operation(summary = "change project's privacy")
    public ResponseEntity<ResponseMessages<String>> privacy(@PathVariable UUID projectId,
                                                            @RequestParam(defaultValue = "true") Boolean isPublic,
                                                            @RequestParam(required = false) AuthenticationMethod authenticationMethod){
        ResponseMessages<String> response = new ResponseMessages<>();
        response.setStatus(true);
        response.setDate(LocalDateTime.now());
        response.setPayload(projectService.changePrivacy(projectId,isPublic,authenticationMethod));
        return ResponseEntity.ok().body(response);
    }

    //Delete Projects
    @DeleteMapping("/projects/{projectName}")
    @Operation(summary = "delete project `OWNER`")
    public ResponseEntity<ResponseMessages<String>> deleteProjects(@PathVariable String projectName){
        ResponseMessages<String> responseDelete = new ResponseMessages<>();
        responseDelete.setDate(LocalDateTime.now());
        responseDelete.setStatus(true);
        responseDelete.setPayload(projectService.deleteProject(projectName));
        return ResponseEntity.ok().body(responseDelete);
    }



    //Add New USER To Project (-Roles-USER)
    @PostMapping("/invite/{gmail}/{projectId}")
    @Operation(summary = "manually insert user to projects")
    public ResponseEntity<ResponseMessages<String>> AddUserToProject(@PathVariable String gmail,
                                                                     @PathVariable UUID projectId,
                                                                     @RequestParam RoleUser roleUser) throws MessagingException {
        ResponseMessages<String> responseInsertUser = new ResponseMessages<>();
        responseInsertUser.setDate(LocalDateTime.now());
        responseInsertUser.setStatus(true);
        responseInsertUser.setPayload(projectService.addUserToManuallyProject(gmail, projectId,roleUser));
        emailService.invitationUser(gmail);
        return ResponseEntity.ok().body(responseInsertUser);
    }

    //Add New USER via Link To Project (-Roles-USER)
    @PostMapping("/link/{userId}/{projectId}")
    @Operation(summary = "link insert user to projects")
    public ResponseEntity<ResponseMessages<String>> link(@PathVariable UUID userId, @PathVariable UUID projectId){
        ResponseMessages<String> responseInsertUser = new ResponseMessages<>();
        responseInsertUser.setDate(LocalDateTime.now());
        responseInsertUser.setStatus(true);
        responseInsertUser.setPayload(projectService.addUserToProject(userId, projectId));
        return ResponseEntity.ok().body(responseInsertUser);
    }

    //Get all member in project
    @GetMapping("/list-member")
    @Operation(summary = "list member projects")
    public ResponseEntity<ResponseMessages<ResponseDetailProject>> listMember(@RequestParam UUID projectId){
        ResponseMessages<ResponseDetailProject> response = new ResponseMessages<>();
        response.setStatus(true);
        response.setDate(LocalDateTime.now());
        response.setPayload(projectService.listMember(projectId));
        return ResponseEntity.ok().body(response);
    }

    //Get Info Project
    @GetMapping("/list-info-project/{projectName}")
    @Operation(summary = "info projects")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> getInfoProject(@PathVariable String projectName){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getInfoProject(projectName));
        return ResponseEntity.ok().body(responses);
    }


    //Get all Info project
    @GetMapping("/all-info-public-project")
    @Operation(summary = "all info public projects")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> getAllInfoPublicProject(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getAllInfoPublicProject());
        return ResponseEntity.ok().body(responses);
    }

    //Get all Info project
    @GetMapping("/all-info-project")
    @Operation(summary = "all info projects `OWNER project`")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> getAllInfoProject(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getAllInfoProject());
        return ResponseEntity.ok().body(responses);
    }

    //Get Favorite Project
    @GetMapping("/favorite-project")
    @Operation(summary = "get all favorite Projects")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> getFavoriteProject(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getFavoriteProject());
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByName/favoriteProject")
    @Operation(summary = "sort favoriteProject by name")
    public ResponseEntity<?> sortFavoriteProjectByName(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortFavoriteProjectByName());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByDate/favoriteProject")
    @Operation(summary = "sort favoriteProject by Date")
    public ResponseEntity<?> sortFavoriteProjectByDate(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortFavoriteProjectByDate());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }


    //Get Favorite Project
    @PutMapping("/update-user-role")
    @Operation(summary = "change user's role")
    public ResponseEntity<ResponseMessages<String>> changeUserRole(@RequestParam UUID userId, @RequestParam RoleUser roleUser, @RequestParam UUID projectId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.modifyUserRole(userId,roleUser,projectId));
        return ResponseEntity.ok().body(responses);
    }

    //Enum Authentication Method
    public enum AuthenticationMethod{
        TOKEN,
        APIKEY
    }

    public enum HttpMethod{
        GET,
        DELETE,
        POST,
        PUT
    }

    public enum RoleUser{
        VIEWER,
        EDITOR
    }

}
