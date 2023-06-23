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
    @Operation(summary = "create endpoint")
    public ResponseEntity<ResponseMessages<Object>> createEndpoint(@RequestParam HttpMethod httpMethod,
                                                                   @RequestParam UUID controllerId,
                                                                   @RequestParam(required = false) String mockIdentify,
                                                                   @RequestBody String requestBody,
                                                                   @RequestParam String customizeURL,
                                                                   HttpServletRequest request) throws JsonProcessingException {

        ResponseMessages<Object> responseMassagesString = new ResponseMessages<>();
        String requestURL = request.getRequestURL().toString();
        String contextPath = request.getContextPath();
        String servletPath = request.getServletPath();
        String baseApiUrl = requestURL.replace(contextPath + servletPath, "");

        UUID currentId = endPointService.getCurrentId(getUsernameOfCurrentUser());
        Object response = endPointService.insertData(httpMethod,requestBody,mockIdentify, currentId, controllerId,customizeURL,baseApiUrl);
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    //Authorize Endpoint with ApiKey (Private Project) - GET
    @GetMapping("/authorization/get/**")
    @Operation(summary = "GET requestURL access by apikey")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> accessApikeyWithGET(HttpServletRequest r,
                                         @RequestParam (required = false) String apiKey) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(23);

        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.accessEndpoint(route,apiKey));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Authorize Endpoint with ApiKey (Private Project) -POST
    @PostMapping("/authorization/post/**")
    @Operation(summary = "POST requestURL access by apikey")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> accessApiKeyWithPOST(HttpServletRequest r,
                                                  @RequestParam (required = false) String apiKey,
                                                  @RequestBody String data) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(24);
        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.accessPOSTRequestURL(route,apiKey,data));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Authorize Endpoint with ApiKey (Private Project) -PUT
    @PutMapping("/authorization/put/**")
    @Operation(summary = "PUT requestURL access by apikey")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> accessApiKeyWithPUT(HttpServletRequest r,
                                                  @RequestParam (required = false) String apiKey,
                                                  @RequestBody String data) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(23);
        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.accessPUTRequestURL(route,apiKey,data));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Authorize Endpoint with ApiKey (Private Project) -DELETE
    @DeleteMapping("/authorization/delete/**")
    @Operation(summary = "DELETE requestURL access by apikey")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> accessApikeyWithDELETE(HttpServletRequest r,
                                                 @RequestParam (required = false) String apiKey) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(26);

        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.accessDeleteRequestURL(route,apiKey));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }


//    Update Endpoint
    @PutMapping("/update-endpoint/{endpointId}")
    @Operation(summary = "modify endpoint")
    public ResponseEntity<ResponseMessages<String>> updateEndpoint(@PathVariable UUID endpointId,
                                                                   @RequestBody String newData,
                                                                   @RequestParam HttpMethod httpMethod) throws JsonProcessingException {
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.UpdateEndPoint(endpointId,newData,httpMethod.name()));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Response data RequestURL of GET method
    @GetMapping("/get/**")
    @Operation(summary = "getting response generated GET requestURL")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> getRequestURL(HttpServletRequest r) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(9);
        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.getData(route));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Response data RequestURL of POST method
    @PostMapping("/post/**")
    @Operation(summary = "getting response generated POST requestURL")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> postRequestURL(HttpServletRequest r,
                                            @RequestBody String data) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(10);
        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.postData(route,data));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Response data RequestURL of PUT method
    @PutMapping("/put/**")
    @Operation(summary = "getting response generated PUT requestURL")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> putRequestURL(HttpServletRequest r,
                                            @RequestBody String data) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(9);
        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.PutData(route,data));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Response data RequestURL of DELETE method
    @DeleteMapping("/delete/**")
    @Operation(summary = "getting response generated DELETE requestURL")
    @Parameters(value = {@Parameter(allowEmptyValue = true)})
    public ResponseEntity<?> deleteRequestURL(HttpServletRequest r) throws JsonProcessingException {

        var uri = r.getRequestURI();
        var route = uri.substring(12);

        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.getData(route));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);

    }
    //Edit Url
    @PutMapping("/endpoint/{endpointId}")
    @Operation(summary = "change requestURL")
    public ResponseEntity<ResponseMessages<String>> updateURL(@RequestParam String path,
                                            @RequestParam String newPath,
                                            @PathVariable UUID endpointId,
                                            HttpServletRequest request) {
        String requestURL = request.getRequestURL().toString();
        String contextPath = request.getContextPath();
        String servletPath = request.getServletPath();
        String baseApiUrl = requestURL.replace(contextPath + servletPath, "");
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.editURL(path,newPath,baseApiUrl,endpointId));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Delete Endpoint if User Roles-Owner
    @DeleteMapping("/endpoint/{endpointId}")
    @Operation(summary = "delete endpoint access `OWNER,EDITOR` of project")
    public ResponseEntity<ResponseMessages<String>> deleteEndPoint(@PathVariable UUID endpointId) {
        ResponseMessages<String> responseDelete = new ResponseMessages<>();
        responseDelete.setDate(LocalDateTime.now());
        responseDelete.setStatus(true);
        responseDelete.setPayload(endPointService.deleteEndpointByOwner(endpointId));
        return ResponseEntity.ok().body(responseDelete);
    }

    //Get all Endpoint base on Method.
    @GetMapping("/filter-endpoint/{projectId}")
    @Operation(summary = "filter requestURL base on method")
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



