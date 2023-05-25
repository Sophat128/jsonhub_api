package com.example.jsonhubapi.features.file;

import com.example.jsonhubapi.model.response.ResponseMessages;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
@Slf4j
//@RequiredArgsConstructor

public class FileController {

    private final FileService fileService;
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }
    // Upload Profile Images
    @PostMapping(value = "/upload-profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload Profile Images")
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> uploadFile(@RequestParam MultipartFile file) throws IOException {
        if (!isImageFile(file)) {
            return ResponseEntity.badRequest().body("Only JPEG, PNG, and TIFF images are allowed.");
        }
        String fileName = fileService.uploadProfileImage(file);
        return ResponseEntity.ok(new FileResponse<>(
                "successfully uploads file",
                201,
                fileName

        ));
    }

    // Upload Profile Images
    @PostMapping(value = "/upload-cover-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload Cover Images")
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> uploadCoverPages(@RequestParam MultipartFile file) throws IOException {
        if (!isImageFile(file)) {
            return ResponseEntity.badRequest().body("Only JPEG, PNG, and TIFF images are allowed.");
        }
        String fileName = fileService.uploadCoverImage(file);
        return ResponseEntity.ok(new FileResponse<>(
                "successfully uploads file",
                201,
                fileName
        ));
    }

    // Get file
    @GetMapping("/file-images")
    @Operation(summary = "getting-files")
    public ResponseEntity<?> getFileByFileName(@RequestParam String fileName) throws IOException {
        ByteArrayResource file = fileService.getFileByFileName(fileName);
        return  ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .body(file);
    }

    //Delete profile images
    @DeleteMapping("/remove-profile")
    @Operation(summary = "delete-profile-image")
    public ResponseEntity<ResponseMessages<String>> deleteProfileFiles(@RequestParam String fileName) {
        ResponseMessages<String> responseDelete = new ResponseMessages<>();
        responseDelete.setDate(LocalDateTime.now());
        responseDelete.setStatus(true);
        responseDelete.setPayload(fileService.deleteProfileImages(fileName));
        return ResponseEntity.ok().body(responseDelete);
    }

    //Delete cover images
    @DeleteMapping("/remove-cover")
    @Operation(summary = "delete-cover-image")
    public ResponseEntity<ResponseMessages<String>> deleteCoverFiles(@RequestParam String fileName) {
        ResponseMessages<String> responseDelete = new ResponseMessages<>();
        responseDelete.setDate(LocalDateTime.now());
        responseDelete.setStatus(true);
        responseDelete.setPayload(fileService.deleteCoverImages(fileName));
        return ResponseEntity.ok().body(responseDelete);
    }
    private boolean isImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null) {
            return contentType.equals("image/jpeg") ||
                    contentType.equals("image/png") ||
                    contentType.equals("image/tiff");
        }
        return false;
    }
}
