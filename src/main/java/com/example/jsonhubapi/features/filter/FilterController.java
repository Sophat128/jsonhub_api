package com.example.jsonhubapi.features.filter;

import com.example.jsonhubapi.model.response.ResponseMessages;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
@Slf4j
public class FilterController {
    private final FilterService filterService;

    public FilterController(FilterService filterService) {
        this.filterService = filterService;
    }

    //Filter find-by
    @GetMapping("/find-by")
    public ResponseEntity<ResponseMessages<List<?>>> findBy(@RequestParam String findBy){
        ResponseMessages<List<?>> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(filterService.findBy(findBy));
        return ResponseEntity.ok().body(responses);
    }
}
