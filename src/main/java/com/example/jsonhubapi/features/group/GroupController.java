package com.example.jsonhubapi.features.group;

import com.example.jsonhubapi.email.EmailService;
import com.example.jsonhubapi.model.response.ResponseMessages;
import com.example.jsonhubapi.model.response.ResponseProject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.mail.MessagingException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
public class GroupController {

    private final GroupService groupService;
    private final EmailService emailService;

    public GroupController(GroupService groupService, EmailService emailService) {
        this.groupService = groupService;
        this.emailService = emailService;
    }

    //Create Project for Endpoint (-Roles-OWNER)
    @PostMapping("/projects")
    @Operation(summary = "Create-Project for Controller")
    public ResponseEntity<ResponseMessages<String>> createProjects(@RequestParam String projectName){
        ResponseMessages<String> responseProjectCreation = new ResponseMessages<>();
        responseProjectCreation.setDate(LocalDateTime.now());
        responseProjectCreation.setStatus(true);
        responseProjectCreation.setPayload(groupService.addProjectName(projectName));
        return ResponseEntity.ok().body(responseProjectCreation);
    }

    //Getting personal projects
    @GetMapping("/personal-projects")
    @Operation(summary = "GET-Personal-Projects")
    public ResponseEntity<ResponseMessages<List<String>>> personalProjects(){
        ResponseMessages<List<String>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(groupService.getPersonalProjects());
        return ResponseEntity.ok().body(responses);
    }

    //Getting personal projects
    @GetMapping("/group-projects")
    @Operation(summary = "GET-Group-Projects")
    public ResponseEntity<ResponseMessages<List<String>>> groupProjects(){
        ResponseMessages<List<String>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(groupService.getGroupProjects());
        return ResponseEntity.ok().body(responses);
    }

    //Get all controller in each project
    @GetMapping("/list-controller")
    @Operation(summary = "GET-ALL-CONTROLLER")
    public ResponseEntity<ResponseMessages<List<String>>> allController(){
        ResponseMessages<List<String>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(groupService.getAllController());
        return ResponseEntity.ok().body(responses);
    }

    //Get Project-Name by Project-id
    @GetMapping("/project-id/{projectName}")
    @Operation(summary = "GET-PROJECT-ID")
    public ResponseEntity<?> getProjectId(@PathVariable String projectName){
        return ResponseEntity.ok().body(groupService.getProjectIdViaProName(projectName));
    }

    //Add Project to Favourite
    @GetMapping("/favourite-projects")
    @Operation(summary = "Favourite-Projects")
    public ResponseEntity<ResponseMessages<String>> favourite(@RequestParam String projectName){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setStatus(true);
        responses.setDate(LocalDateTime.now());
        responses.setPayload(groupService.isFavourite(projectName));
        return ResponseEntity.ok().body(responses);
    }

    //Update Api-Key
    @PutMapping("/apikey")
    @Operation(summary = "Update Api-key")
    public ResponseEntity<?> updateApiKey(@RequestParam String projectName,
                                          @RequestParam String newApiKey){
        groupService.updateApiKey(projectName, newApiKey);
        return ResponseEntity.ok().body("Update Successfully");
    }

    //Check Api Key
    @GetMapping("/check/{ApiKey}")
    @Operation(summary = "Check Api-key")
    public ResponseEntity<ResponseMessages<Boolean>> checkApiKey(@PathVariable String ApiKey, @RequestParam String projectName){
        ResponseMessages<Boolean> responses = new ResponseMessages<>();
        responses.setStatus(true);
        responses.setDate(LocalDateTime.now());
        responses.setPayload(groupService.isTrue(ApiKey,projectName));
        return ResponseEntity.ok().body(responses);
    }

    //Get All Project of User
    @GetMapping("/projects")
    @Operation(summary = "getting all project of owner")
    public ResponseEntity<ResponseMessages<List<ResponseProject>>> getAllProject(){
        ResponseMessages<List<ResponseProject>> responses = new ResponseMessages<>();
        responses.setPayload(groupService.getAllProjectOfUser());
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Use Apikey to get Owner Project Token
    @GetMapping("/token/{apiKey}")
    public ResponseEntity<ResponseMessages<String>> getToken(@PathVariable String apiKey){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setPayload(groupService.getToken(apiKey));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Get All Public Project of User
    @GetMapping("/public/projects")
    @Operation(summary = "getting all public projects")
    public ResponseEntity<?> publicProject(){
        return ResponseEntity.ok().body(groupService.publicProjects());
    }

    //Get All private Project of Owner
    @GetMapping("/private/projects")
    @Operation(summary = "can see if you are owner")
    public ResponseEntity<?> privateProject(){
        return ResponseEntity.ok().body(groupService.privateProjects());
    }

    //Change Privacy Project
    @GetMapping("/privacy/{projectId}")
    @Operation(summary = "project's privacy")
    public ResponseEntity<ResponseMessages<String>> privacy(@PathVariable Integer projectId, @RequestParam(defaultValue = "true") Boolean isPublic){
        ResponseMessages<String> response = new ResponseMessages<>();
        response.setStatus(true);
        response.setDate(LocalDateTime.now());
        response.setPayload(groupService.changePrivacy(projectId,isPublic));
        return ResponseEntity.ok().body(response);
    }

    //Delete Projects
    @DeleteMapping("/projects")
    @Operation(summary = "delete project (OWNER)")
    public ResponseEntity<ResponseMessages<String>> deleteProjects(@RequestParam String projectName){
        ResponseMessages<String> responseDelete = new ResponseMessages<>();
        responseDelete.setDate(LocalDateTime.now());
        responseDelete.setStatus(true);
        responseDelete.setPayload(groupService.deleteProject(projectName));
        return ResponseEntity.ok().body(responseDelete);
    }

    //Add New USER To Project (-Roles-USER)
    @PostMapping("/invite/{userId}/{projectId}")
    @Operation(summary = "Manually-Insert-User-To-Projects")
    public ResponseEntity<ResponseMessages<String>> AddUserToProject(@PathVariable UUID userId, @PathVariable Integer projectId) throws MessagingException {
        ResponseMessages<String> responseInsertUser = new ResponseMessages<>();
        responseInsertUser.setDate(LocalDateTime.now());
        responseInsertUser.setStatus(true);
        responseInsertUser.setPayload(groupService.addUserToProject(userId, projectId));
        emailService.sendMassages(groupService.getUserEmail(userId));
        return ResponseEntity.ok().body(responseInsertUser);
    }

    //Add New USER via Link To Project (-Roles-USER)
    @PostMapping("/link/{userId}/{projectId}")
    @Operation(summary = "Link-Insert-User-To-Projects")
    public ResponseEntity<ResponseMessages<String>> link(@PathVariable UUID userId, @PathVariable Integer projectId) throws MessagingException {
        ResponseMessages<String> responseInsertUser = new ResponseMessages<>();
        responseInsertUser.setDate(LocalDateTime.now());
        responseInsertUser.setStatus(true);
        responseInsertUser.setPayload(groupService.addUserToProject(userId, projectId));
        return ResponseEntity.ok().body(responseInsertUser);
    }

}
