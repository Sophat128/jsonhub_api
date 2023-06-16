package com.example.jsonhubapi.features.endpoint;

import com.example.jsonhubapi.model.response.ResponseMessages;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
@Slf4j
public class EndpointController {

    private final EndPointService endPointService;

    public EndpointController(EndPointService endPointService) {
        this.endPointService = endPointService;
    }


    //Auto Creating End-Point
    @PostMapping("/endpoint")
    @Operation(summary = "create-endpoint")
    public ResponseEntity<ResponseMessages<String>> createEndpoint(@RequestParam HttpMethod httpMethod,
                                                                   @RequestParam UUID controllerId,
                                                                   @RequestParam(required = false) String mockIdentify,
                                                                   @RequestBody String requestBody,
                                                                   @RequestParam String route) throws JsonProcessingException {

        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        UUID currentId = endPointService.getCurrentId(getUsernameOfCurrentUser());
        String response = endPointService.insertData(httpMethod,requestBody,mockIdentify, currentId, controllerId,route);
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    //POST-Data Endpoint
    @PostMapping("/post-data-endpoint")
    @Operation(summary = "POST-Data-Endpoint (Fake Response)")
    public ResponseEntity<ResponseMessages<Object>> postDataToEndpoint(@RequestParam UUID route , @RequestBody String data) throws JsonProcessingException {
        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.postData(route,data));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Delete-Data Endpoint
    @DeleteMapping("/delete-data-endpoint")
    @Operation(summary = "DELETE-Data-Endpoint (Fake Response)")
    public ResponseEntity<ResponseMessages<Object>> responseDeleteDataToEndpoint(@RequestParam UUID route) throws JsonProcessingException {
        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.deleteMethod(route));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Update-Data Endpoint
    @PutMapping("/update-data-endpoint")
    @Operation(summary = "update-Data-Endpoint (Fake Response)")
    public ResponseEntity<ResponseMessages<Object>> responseUpdateDataToEndpoint(@RequestParam UUID route, @RequestBody String data) throws JsonProcessingException {
        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.updateMethod(route,data));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Update Endpoint
    @PutMapping("/update-endpoint")
    @Operation(summary = "Update-Endpoint")
    public ResponseEntity<ResponseMessages<String>> updateEndpoint(@RequestParam UUID endpointId,
                                                                   @RequestBody String newData,
                                                                   @RequestParam HttpMethod httpMethod) throws JsonProcessingException {
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.UpdateEndPoint(endpointId,newData,httpMethod.name()));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Generate Endpoint without Domain
//    @GetMapping("/mock/{endpoint}")
//    @Operation(summary = "generate-default-endpoint")
//    public ResponseEntity<ResponseMessages<Object>> getEndpoint(@PathVariable("endpoint") UUID endpoint) throws JsonProcessingException {
//        ResponseMessages<Object> responseEndpointData = new ResponseMessages<>();
//        responseEndpointData.setDate(LocalDateTime.now());
//        responseEndpointData.setStatus(true);
//        responseEndpointData.setPayload(endPointService.getDataEndPoint(endpoint));
//        return ResponseEntity.ok().body(responseEndpointData);
//    }

    @GetMapping("/mock/**")
    @Operation(summary = "customize-url")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> callMockEndpoint(HttpServletRequest r) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(10);

        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.getData(route));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);

    }
    //Get-Endpoint-URL by Route
    @GetMapping("/endpoint-url/**")
    @Operation(summary = "get-endpoint-url-by-routes")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> endpointUrl(HttpServletRequest r){

        var uri = r.getRequestURI();
        var route = uri.substring(18);

        ResponseMessages<UUID> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.getEndpointURL(route));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);

    }
    //Edit Url
    @PutMapping("/endpoint")
    @Operation(summary = "modify-url-endpoint")
    public ResponseEntity<?> updateURL(@RequestParam String path,
                                       @RequestParam String newPath) {
        endPointService.editURL(path,newPath);
        return ResponseEntity.ok().body("New URL: http://localhost:8080/api/mock/" + newPath);
    }

    //Delete Endpoint if User Roles-Owner
    @DeleteMapping("/endpoint")
    @Operation(summary = "delete-endpoint (OWNER AND EDITOR)")
    public ResponseEntity<ResponseMessages<String>> deleteEndPoint(@RequestParam UUID endpointId) {
        ResponseMessages<String> responseDelete = new ResponseMessages<>();
        responseDelete.setDate(LocalDateTime.now());
        responseDelete.setStatus(true);
        responseDelete.setPayload(endPointService.deleteEndpointByOwner(endpointId));
        return ResponseEntity.ok().body(responseDelete);
    }

    //Get all Endpoint base on Method.
    @GetMapping("/filter-endpoint/{projectId}")
    @Operation(summary = "filter to get endpoint base on method")
    public ResponseEntity<ResponseMessages<List<ResponseListAndInfoEndpoint>>> listAllEndpoint(@PathVariable UUID projectId,
                                                                                                              @RequestParam HttpMethod method) throws IOException {
        ResponseMessages<List<ResponseListAndInfoEndpoint>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(endPointService.getListEndpoint(projectId,method));
        return ResponseEntity.ok().body(responses);
    }

    String getUsernameOfCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }

    public enum HttpMethod {
        GET,
        DELETE,
        POST,
        PUT
    }

}



