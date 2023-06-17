package com.example.jsonhubapi.features.project;

import com.example.jsonhubapi.email.EmailService;
import com.example.jsonhubapi.model.response.ResponseMessages;
import com.example.jsonhubapi.model.response.ResponseProject;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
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
    @Operation(summary = "Create-Project for Controller")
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
    @Operation(summary = "Create-Project for Controller")
    public ResponseEntity<ResponseMessages<ResponseProjectCreation>> getApikey(@PathVariable UUID projectId){
        ResponseMessages<ResponseProjectCreation> response = new ResponseMessages<>();
        response.setDate(LocalDateTime.now());
        response.setStatus(true);
        response.setPayload(projectService.getSpecificApikey(projectId));
        return ResponseEntity.ok().body(response);
    }

    //Update Project (By-OWNER)
    @PutMapping("/projects/{projectId}")
    @Operation(summary = "Update project (access-by-owner)")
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
    @Operation(summary = "GET-Personal-Projects")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> personalProjects(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getPersonalProjects());
        return ResponseEntity.ok().body(responses);
    }

    //Filter by METHOD
    @GetMapping("/filter-method/{projectId}")
    @Operation(summary = "Filter-Method-In-Specific-Project")
    public ResponseEntity<ResponseMessages<List<EndpointResponse>>> filterMethod(@PathVariable UUID projectId,
                                                                 @RequestParam HttpMethod httpMethod){
        ResponseMessages<List<EndpointResponse>> response = new ResponseMessages<>();
        response.setDate(LocalDateTime.now());
        response.setStatus(true);
        response.setPayload(projectService.getListRequestURL(projectId,httpMethod));
        return ResponseEntity.ok().body(response);
    }

    //Getting personal projects
    @GetMapping("/group-projects")
    @Operation(summary = "GET-Group-Projects")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> groupProjects(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getGroupProjects());
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByDate/groupProject")
    @Operation(summary = "Sort groupProject by date")
    public ResponseEntity<?> sortGroupProjectByDate(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortGroupProjectByDate());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByName/groupProject")
    @Operation(summary = "Sort groupProject by name")
    public ResponseEntity<?> sortGroupProjectByName(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortGroupProjectByName());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }


    //Get all controller in each project
    @GetMapping("/list-controller")
    @Operation(summary = "get-all-controller-of-owner-project")
    public ResponseEntity<ResponseMessages<List<ResponseProjectAndControllerInfo>>> allController(){
        ResponseMessages<List<ResponseProjectAndControllerInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getAllController());
        return ResponseEntity.ok().body(responses);
    }

    //Get Project-Name by Project-id
    @GetMapping("/project-id/{projectName}")
    @Operation(summary = "GET-PROJECT-ID")
    public ResponseEntity<?> getProjectId(@PathVariable String projectName){
        return ResponseEntity.ok().body(projectService.getProjectIdViaProName(projectName));
    }

    //Add Project to Favourite
    @PostMapping("/favourite-projects")
    @Operation(summary = "Favourite-Projects")
    public ResponseEntity<ResponseMessages<String>> favourite(@RequestParam UUID projectId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setStatus(true);
        responses.setDate(LocalDateTime.now());
        responses.setPayload(projectService.isFavorite(projectId));
        return ResponseEntity.ok().body(responses);
    }

    //Update Api-Key
    @PutMapping("/apikey")
    @Operation(summary = "Update Api-key")
    public ResponseEntity<?> updateApiKey(@RequestParam String projectName,
                                          @RequestParam String newApiKey){
        String message = projectService.updateApiKey(projectName, newApiKey);
        return ResponseEntity.ok().body(message);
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
    @Operation(summary = "Sort myProject by name")
    public ResponseEntity<?> sortMyProjectByName(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortMyProjectByName());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByDate/myProject")
    @Operation(summary = "Sort myProject by date")
    public ResponseEntity<?> sortMyProjectByDate(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortMyProjectByDate());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }
    //Remove user from project
    @DeleteMapping("/remove-member/{projectId}")
    @Operation(summary = "remove member from project")
    public ResponseEntity<ResponseMessages<String>> removeMember(@PathVariable UUID projectId,
                                                                 @RequestParam UUID userId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setPayload(projectService.removeMember(projectId,userId));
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

    //Get All private Project of Owner
    @GetMapping("/private/projects")
    @Operation(summary = "can see if you are owner")
    public ResponseEntity<?> privateProject(){
        return ResponseEntity.ok().body(projectService.privateProjects());
    }

    //Change Privacy Project
    @PutMapping("/privacy/{projectId}")
    @Operation(summary = "project's privacy")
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
    @DeleteMapping("/projects")
    @Operation(summary = "delete project (OWNER)")
    public ResponseEntity<ResponseMessages<String>> deleteProjects(@RequestParam String projectName){
        ResponseMessages<String> responseDelete = new ResponseMessages<>();
        responseDelete.setDate(LocalDateTime.now());
        responseDelete.setStatus(true);
        responseDelete.setPayload(projectService.deleteProject(projectName));
        return ResponseEntity.ok().body(responseDelete);
    }

    //Add New USER To Project (-Roles-USER)
    @PostMapping("/invite/{gmail}/{projectId}")
    @Operation(summary = "Manually-Insert-User-To-Projects")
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
    @Operation(summary = "Link-Insert-User-To-Projects")
    public ResponseEntity<ResponseMessages<String>> link(@PathVariable UUID userId, @PathVariable UUID projectId){
        ResponseMessages<String> responseInsertUser = new ResponseMessages<>();
        responseInsertUser.setDate(LocalDateTime.now());
        responseInsertUser.setStatus(true);
        responseInsertUser.setPayload(projectService.addUserToProject(userId, projectId));
        return ResponseEntity.ok().body(responseInsertUser);
    }

    //Get all member in project
    @GetMapping("/list-member")
    @Operation(summary = "list-member-projects")
    public ResponseEntity<ResponseMessages<ResponseDetailProject>> listMember(@RequestParam UUID projectId){
        ResponseMessages<ResponseDetailProject> response = new ResponseMessages<>();
        response.setStatus(true);
        response.setDate(LocalDateTime.now());
        response.setPayload(projectService.listMember(projectId));
        return ResponseEntity.ok().body(response);
    }

    //Get Info Project
    @GetMapping("/list-info-project/{projectName}")
    @Operation(summary = "Info Projects")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> getInfoProject(@PathVariable String projectName){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getInfoProject(projectName));
        return ResponseEntity.ok().body(responses);
    }


    //Get all Info project
    @GetMapping("/all-info-public-project")
    @Operation(summary = "All Info Projects -> Public (USER VIEW)")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> getAllInfoPublicProject(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getAllInfoPublicProject());
        return ResponseEntity.ok().body(responses);
    }

    //Get all Info project
    @GetMapping("/all-info-project")
    @Operation(summary = "All Info Projects -> Owner Project")
    public ResponseEntity<ResponseMessages<List<ResponseInfo>>> getAllInfoProject(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(projectService.getAllInfoProject());
        return ResponseEntity.ok().body(responses);
    }

    //Authorize Endpoint with ApiKey (Private Project)
    @GetMapping("/authorization/**")
    @Operation(summary = "access endpoint via apikey")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> endpointUrl(HttpServletRequest r,
                                         @RequestParam (required = false) String apiKey) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(19);

        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(projectService.accessEndpoint(route,apiKey));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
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
    @Operation(summary = "Sort favoriteProject by name")
    public ResponseEntity<?> sortFavoriteProjectByName(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortFavoriteProjectByName());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    @GetMapping("/sortByDate/favoriteProject")
    @Operation(summary = "Sort favoriteProject by Date")
    public ResponseEntity<?> sortFavoriteProjectByDate(){
        ResponseMessages<List<ResponseInfo>> responses = new ResponseMessages<>();
        responses.setPayload(projectService.sortFavoriteProjectByDate());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }


    //Get Favorite Project
    @PutMapping("/update-user-role")
    @Operation(summary = "owner modify user role")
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
