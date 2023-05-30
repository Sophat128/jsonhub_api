package com.example.jsonhubapi.features.endpoint;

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

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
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

        String response = endPointService.insertData(httpMethod,requestBody, mockIdentify, currentId, controllerId,route);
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
    public ResponseEntity<ResponseMessages<String>> updateEndpoint(@RequestParam UUID endpoint , @RequestBody String newData) throws JsonProcessingException {
        ResponseMessages<String> responses = new ResponseMessages<>();
        responses.setPayload(endPointService.UpdateEndPoint(endpoint,newData));
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        return ResponseEntity.ok().body(responses);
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


//    @GetMapping("/tester/**")
//    @Parameters(value = {@Parameter(allowEmptyValue = true)})
//    public ResponseEntity<?> callMockEndpoint(HttpServletRequest r){
//        //api/v1/sak
//        var uri = r.getRequestURI();
//        log.info(uri);
//        var route = uri.substring(13);
//        log.info(route);
//
//        return ResponseEntity.ok().body(
//                new HashMap<String, String>(){{
//                    put("uri", uri);
//                    put("userDefinedRoute", route);
//                }}
//        );
//    }


//    //Insert Customize URL
//    @GetMapping("/customize/{route}")
//    @Operation(summary = "Customize URL")
//    public ResponseEntity<ResponseMessages<String>> customURL(@PathVariableWithParameters(value = @Parameters(value = {@Parameter(allowEmptyValue = true)})) String route,
//                                                              @RequestParam UUID endpoint){
//        ResponseMessages<String> responses = new ResponseMessages<>();
//        responses.setStatus(true);
//        responses.setPayload(endPointService.customizeURL(route,endpoint));
//        responses.setDate(LocalDateTime.now());
//        return ResponseEntity.ok().body(responses);
//    }
//

    //Get Data from Customize URL
    @GetMapping("/{routes:.+}")
    @Operation(summary = "Data from Customize URL")
    public ResponseEntity<ResponseMessages<Object>> tester(
            @PathVariable String routes,
            HttpServletRequest request
    ) throws JsonProcessingException {
        String decodedRoutes = URLDecoder.decode(routes, StandardCharsets.UTF_8);

        ResponseMessages<Object> responses = new ResponseMessages<>();
        responses.setStatus(true);
        responses.setPayload(endPointService.getData(decodedRoutes));
        responses.setDate(LocalDateTime.now());

        String requestUrl = request.getRequestURL().toString();
        String queryString = request.getQueryString();
        String responseUrl = requestUrl + "?" + queryString;

        return ResponseEntity.ok().header("Request-URL", responseUrl).body(responses);
    }


    //Edit Url
    @PutMapping("/endpoint")
    @Operation(summary = "modify-url-endpoint")
    public ResponseEntity<?> updateURL(@RequestParam String path,
                                       @RequestParam String newPath) {
        endPointService.editURL(path,newPath);
        return ResponseEntity.ok().body("New URL: http://localhost:8080/api/" + newPath);
    }

    //Delete Endpoint if User Roles-Owner
    @DeleteMapping("/endpoint")
    @Operation(summary = "delete-endpoint (OWNER AND EDITOR)")
    public ResponseEntity<ResponseMessages<String>> deleteEndPoint(@RequestParam String controllerName,
                                                         @RequestParam UUID currentEndpoint) {
        ResponseMessages<String> responseDelete = new ResponseMessages<>();
        responseDelete.setDate(LocalDateTime.now());
        responseDelete.setStatus(true);
        responseDelete.setPayload(endPointService.deleteEndpointByOwner(controllerName,currentEndpoint));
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

    public enum HttpMethod {
        GET,
        DELETE,
        POST,
        PUT
    }



}



