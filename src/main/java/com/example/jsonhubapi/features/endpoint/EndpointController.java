package com.example.jsonhubapi.features.endpoint;

import com.example.jsonhubapi.features.user.UserRepository;
import com.example.jsonhubapi.model.response.ResponseMessages;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.UUID;


@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
@Slf4j
public class EndpointController {

    private final EndPointService endPointService;
    private final UserRepository userRepository;

    public EndpointController(EndPointService endPointService, UserRepository userRepository) {
        this.endPointService = endPointService;
        this.userRepository = userRepository;
    }


    //Auto Creating End-Point
    @PostMapping("/endpoint")
    @Operation(summary = "create-endpoint")
    public ResponseEntity<ResponseMessages<String>> createEndpoint(@RequestParam String jsonData,
                                                                   @RequestParam String version,
                                                                   @RequestParam Integer controllerId,
                                                                   @RequestParam String mockIdentify,@RequestBody String requestBody) throws JsonProcessingException {

        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();

        String endpointName = UUID.randomUUID().toString();
        UUID currentId = endPointService.getCurrentId(getUsernameOfCurrentUser());
        String currentUsername = userRepository.getUsernameByEmail(getUsernameOfCurrentUser());
        String controllerName = endPointService.getControllerName(controllerId);

        endPointService.insertData(UUID.fromString(endpointName), requestBody, mockIdentify, currentId, controllerId);

//        endPointService.insertUrl(UUID.fromString(endpointName), currentUsername, controllerName, version, jsonData);

        responseMassagesString.setPayload(endpointName);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    //Update Endpoint
    @PutMapping("/update-endpoint")
    @Operation(summary = "Update-Endpoint")
    public ResponseEntity<ResponseMessages<String>> updateEndpoint(@RequestParam UUID endpoint , @RequestBody String newData) throws JsonProcessingException {
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.UpdateEndPoint(endpoint,newData));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
    }

    //Get UserID via Email
    @PostMapping("/user-id")
    @Operation(summary = "get-user-id-by-email")
    public ResponseEntity<?> getUserID(@RequestParam String email) {
        UUID userID = endPointService.getUserIdByEmail(email);
        return ResponseEntity.ok().body("User-ID: " + userID);
    }

    //Generate Endpoint without Domain
    @GetMapping("/mock/{endpoint}")
    @Operation(summary = "generate-default-endpoint")
    public ResponseEntity<ResponseMessages<Object>> getEndpoint(@PathVariable("endpoint") UUID endpoint) throws JsonProcessingException {

        ResponseMessages<Object> responseEndpointData = new ResponseMessages<>();

        responseEndpointData.setDate(LocalDateTime.now());
        responseEndpointData.setStatus(true);
        responseEndpointData.setPayload(endPointService.getDataEndPoint(endpoint));

        return ResponseEntity.ok().body(responseEndpointData);

    }

//    //Custom Url End-Point
//    @GetMapping("/{username}/mock/{projectName}/{version}/{endpoint_data}")
//    @Operation(summary = "customize-endpoint")
//    public ResponseEntity<ResponseMessages<Object>> getEndpoint(@PathVariable("username") String username,
//                                                            @PathVariable("projectName") String projectName,
//                                                            @PathVariable("version") String version,
//                                                            @PathVariable("endpoint_data") UUID endpoint) throws JsonProcessingException {
//
//        ResponseMessages<Object> responseEndpointData = new ResponseMessages<>();
//        responseEndpointData.setDate(LocalDateTime.now());
//        responseEndpointData.setStatus(true);
//        responseEndpointData.setPayload(endPointService.getDataEndPoint(endpoint));
//        return ResponseEntity.ok().body(responseEndpointData);
//
//    }

    //using Json
//    @GetMapping("/{customize}")
//    @Operation(summary = "customize-endpoint-with-json")
//    public ResponseEntity<ResponseMessages<Object>> getEndpointV1(@PathVariable("customize") String customize) throws JsonProcessingException {
//
//        UUID endpoint = endPointService.getEndpointCustom(customize);
//
//        ResponseMessages<Object> responseEndpointData = new ResponseMessages<>();
//        responseEndpointData.setDate(LocalDateTime.now());
//        responseEndpointData.setStatus(true);
//        responseEndpointData.setPayload(endPointService.getDataEndPoint(endpoint));
//
//        return ResponseEntity.ok().body(responseEndpointData);
//    }

    //Test Custom
    @GetMapping("/testing/{customize1:.+}")
    @Operation(summary = "customize-endpoint-with-json")
    public String test(@PathVariable String customize1) {
        endPointService.UpdateThis(customize1);
        return "Hi";
    }

    @GetMapping("/tester/**")
    public ResponseEntity<?> callMockEndpoint(HttpServletRequest r) {
        //api/v1/sak
        var uri = r.getRequestURI();
        log.info(uri);
        var route = uri.substring(13);
        log.info(route);

        return ResponseEntity.ok().body(
                new HashMap<String, String>(){{
                    put("uri", uri);
                    put("userDefinedRoute", route);
                }}
        );
    }


    //Edit Url
    @PutMapping("/endpoint")
    @Operation(summary = "modify-url-endpoint")
    public ResponseEntity<?> updateURL(@RequestParam UUID endpointData,
                                       @RequestParam String username,
                                       @RequestParam String projectName) {
        endPointService.editURL(endpointData, username, projectName);
        return ResponseEntity.ok().body("New URL: " + "api/" + username + "/mock/" + projectName);
    }

    //Delete Endpoint if User Roles-Owner
    @DeleteMapping("/endpoint")
    @Operation(summary = "delete-endpoint (OWNER)")
    public ResponseEntity<ResponseMessages<String>> deleteEndPoint(@RequestParam String controllerName,
                                                         @RequestParam UUID currentEndpoint) {
        UUID currentId = endPointService.getCurrentId(getUsernameOfCurrentUser());

        ResponseMessages<String> responseDelete = new ResponseMessages<>();
        responseDelete.setDate(LocalDateTime.now());
        responseDelete.setStatus(true);
        responseDelete.setPayload(endPointService.deleteEndpointByOwner(currentId,controllerName,currentEndpoint));
        return ResponseEntity.ok().body(responseDelete);
    }

    String getUsernameOfCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }

}



