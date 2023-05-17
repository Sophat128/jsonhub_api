package com.example.jsonhubapi.features.controller;

import com.example.jsonhubapi.model.response.ResponseMessages;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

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
    @GetMapping("/controller")
    @Operation(summary = "get-Controller")
    public ResponseEntity<ResponseMessages<List<String>>> getController(){
        ResponseMessages<List<String>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.getAll());
        return ResponseEntity.ok().body(responses);
    }

    //Create Controller of Projects
    @PostMapping("/insert")
    @Operation(summary = "Create-Controller")
    public ResponseEntity<ResponseMessages<String>> createController(@RequestBody Controller controller,
                                                                         @RequestParam Integer projectId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.insertController(controller,projectId));
        return ResponseEntity.ok().body(responses);
    }

    //Update Controller
    @PutMapping("/update")
    @Operation(summary = "Update-Controller")
    public ResponseEntity<ResponseMessages<String>> updateController(@RequestParam String controllerName, @RequestParam Integer controllerId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.updateController(controllerName,controllerId));
        return ResponseEntity.ok().body(responses);
    }

    //Delete Controller
    @DeleteMapping("/delete/{controllerId}")
    @Operation(summary = "Delete-Controller")
    public ResponseEntity<ResponseMessages<String>> deleteController(@PathVariable Integer controllerId){
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.deleteController(controllerId));
        return ResponseEntity.ok().body(responses);
    }

    //Get Endpoint of Controller
    @GetMapping("/list-endpoint/{controllerName}")
    @Operation(summary = "endpoint-Controller")
    public ResponseEntity<ResponseMessages<List<String>>> endpointController(@PathVariable String controllerName){
        ResponseMessages<List<String>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(controllerService.endpointController(controllerName));
        return ResponseEntity.ok().body(responses);
    }


}
