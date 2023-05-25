package com.example.jsonhubapi.features.file;

import com.example.jsonhubapi.exception.InternalServerErrorException;
import com.example.jsonhubapi.exception.NotFoundExceptionClass;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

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
    @PostMapping(value = "/upload-images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload Images")
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> uploadFile(@RequestParam(required = false) MultipartFile profileUpload,
                                        @RequestParam(required = false) MultipartFile coverUpload) throws IOException {

        if(profileUpload != null){
            if (!isImageFile(profileUpload)){
                return ResponseEntity.badRequest().body("Only JPEG, PNG, and TIFF images are allowed.");
            }
            fileService.uploadProfileImage(profileUpload);
            if(coverUpload != null){
                if (!isImageFile(coverUpload)){
                    return ResponseEntity.badRequest().body("Only JPEG, PNG, and TIFF images are allowed.");
                }
                fileService.uploadCoverImage(coverUpload);
                return ResponseEntity.ok(new FileResponse(
                        "successfully uploads file",
                        201
                ));
            }
            return ResponseEntity.ok(new FileResponse(
                    "Profile upload successfully",
                    201
            ));
        }
        if (!isImageFile(coverUpload)){
            return ResponseEntity.badRequest().body("Only JPEG, PNG, and TIFF images are allowed.");
        }
        fileService.uploadCoverImage(coverUpload);
        return ResponseEntity.ok(new FileResponse(
                "Cover upload successfully",
                201
        ));
    }

    // Get file
    @GetMapping("/file-images")
    @Operation(summary = "getting-files")
    public ResponseEntity<?> getFileByFileName(@RequestParam String fileName) {
        String filePath = "src/main/resources/images/" + fileName;
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            throw new NotFoundExceptionClass("File Not Found");
        }

        try {
            ByteArrayResource file = fileService.getFileByFileName(fileName);
            return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                        .body(file);

        } catch (IOException e) {
            throw new InternalServerErrorException("An error occurred while processing the file.", e);
        }
    }


    //Delete profile images
//    @DeleteMapping("/remove-profile")
//    @Operation(summary = "delete-profile-image")
//    public ResponseEntity<ResponseMessages<String>> deleteProfileFiles(@RequestParam String fileName) {
//        ResponseMessages<String> responseDelete = new ResponseMessages<>();
//        responseDelete.setDate(LocalDateTime.now());
//        responseDelete.setStatus(true);
//        responseDelete.setPayload(fileService.deleteProfileImages(fileName));
//        return ResponseEntity.ok().body(responseDelete);
//    }
//
//    //Delete cover images
//    @DeleteMapping("/remove-cover")
//    @Operation(summary = "delete-cover-image")
//    public ResponseEntity<ResponseMessages<String>> deleteCoverFiles(@RequestParam String fileName) {
//        ResponseMessages<String> responseDelete = new ResponseMessages<>();
//        responseDelete.setDate(LocalDateTime.now());
//        responseDelete.setStatus(true);
//        responseDelete.setPayload(fileService.deleteCoverImages(fileName));
//        return ResponseEntity.ok().body(responseDelete);
//    }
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
