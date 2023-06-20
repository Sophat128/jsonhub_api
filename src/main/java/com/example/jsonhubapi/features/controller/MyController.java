package com.example.jsonhubapi.features.controller;

import com.example.jsonhubapi.model.response.ResponseMessages;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
public class MyController {

    private final ControllerService controllerService;

    public MyController(ControllerService controllerService) {
        this.controllerService = controllerService;
    }

    //Get Controller of Projects
//    @GetMapping("/controller/{projectName}")
//    @Operation(summary = "get all controller (specific project)")
//    public ResponseEntity<ResponseMessages<List<ResponseInfoController>>> getController(@PathVariable String projectName){
//        ResponseMessages<List<ResponseInfoController>> responses = new ResponseMessages<>();
//        responses.setDate(LocalDateTime.now());
//        responses.setStatus(true);
//        responses.setPayload(controllerService.getAll(projectName));
//        return ResponseEntity.ok().body(responses);
//    }

    //Get Info Controller
    @GetMapping("/info-controller/{projectId}")
    @Operation(summary = "list endpoint of controller (specific project)")
    public ResponseEntity<ResponseMessages<AllInfoController>> infoController(@PathVariable UUID projectId) throws JsonProcessingException {
        ResponseMessages<AllInfoController> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.informationController(projectId));
        return ResponseEntity.ok().body(responses);
    }

    //Create Controller of Projects
    @PostMapping("/insert")
    @Operation(summary = "create controller")
    public ResponseEntity<ResponseMessages<String>> createController(@RequestBody Controller controller,
                                                                     @RequestParam UUID projectId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.insertController(controller,projectId));
        return ResponseEntity.ok().body(responses);
    }

    //Get All info Endpoint of Controller-name and project-id
    @GetMapping("/list-endpoint/{controllerName}/{projectId}")
    @Operation(summary = "list endpoint of specific controller (specific project)")
    public ResponseEntity<ResponseMessages<List<ResponseListAndInfoEndpoint>>> getListEndpoint(@PathVariable String controllerName, @PathVariable UUID projectId) throws JsonProcessingException {
        ResponseMessages<List<ResponseListAndInfoEndpoint>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.listEndpointController(controllerName,projectId));
        return ResponseEntity.ok().body(responses);
    }

    //Get ControllerId by ControllerName and ProjectId
//    @GetMapping("/controllerId")
//    @Operation(summary = "endpoint-Controller")
//    public ResponseEntity<ResponseMessages<UUID>> getControllerId(@RequestParam String controllerName, @RequestParam UUID projectId){
//        ResponseMessages<UUID> responses = new ResponseMessages<>();
//        responses.setDate(LocalDateTime.now());
//        responses.setStatus(true);
//        responses.setPayload(controllerService.controllerId(controllerName,projectId));
//        return ResponseEntity.ok().body(responses);
//    }

    //Update Controller
    @PutMapping("/update/{controllerId}")
    @Operation(summary = "update controller name")
    public ResponseEntity<ResponseMessages<String>> updateController(@RequestParam String newControllerName, @PathVariable UUID controllerId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.updateController(newControllerName,controllerId));
        return ResponseEntity.ok().body(responses);
    }

    //Delete Controller
    @DeleteMapping("/delete/{controllerId}")
    @Operation(summary = "delete controller")
    public ResponseEntity<ResponseMessages<String>> deleteController(@PathVariable UUID controllerId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.deleteController(controllerId));
        return ResponseEntity.ok().body(responses);
    }

    //Get Endpoint of Controller
//    @GetMapping("/list-endpoint")
//    @Operation(summary = "endpoint-Controller")
//    public ResponseEntity<ResponseMessages<List<String>>> endpointController(@RequestParam String controllerName, @RequestParam UUID projectId){
//        ResponseMessages<List<String>> responses = new ResponseMessages<>();
//        responses.setDate(LocalDateTime.now());
//        responses.setStatus(true);
//        responses.setPayload(controllerService.endpointController(controllerName,projectId));
//        return ResponseEntity.ok().body(responses);
//    }


}
