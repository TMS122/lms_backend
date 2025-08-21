package com.example.sms.Controllers;

import com.example.sms.Models.Materials;
import com.example.sms.Services.MaterialService;
import com.example.sms.Services.ResponseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/materials")
@CrossOrigin(origins = "*")
public class MaterialController {

    @Autowired
    private MaterialService materialsService;

    @GetMapping("/{id}")
    public ResponseEntity<?> getMaterialById(@PathVariable Integer id) {
        try {
            System.out.println("Get material request for ID: " + id);
            
            Optional<Materials> material = materialsService.getMaterialById(id);
            if (material.isPresent()) {
                Materials materialData = material.get();
                System.out.println("Material found: " + materialData.getTitle());
                System.out.println("Material file name: " + materialData.getMaterialFile());
                System.out.println("Has file content: " + (materialData.getMaterial() != null && materialData.getMaterial().length > 0));
                
                // Convert byte[] to Base64
                if (materialData.getMaterial() != null) {
                    String base64Content = Base64.getEncoder().encodeToString(materialData.getMaterial());
                    materialData.setMaterial(null); // Clear the byte array
                    materialData.setBase64Content(base64Content); // Add this field to your Materials entity
                    System.out.println("Base64 content length: " + base64Content.length());
                }
                
                return ResponseEntity.ok(ResponseService.createSuccessResponse(
                        "Material retrieved successfully", materialData));
            } else {
                System.out.println("Material not found with id: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("Material not found with id: " + id));
            }
        } catch (Exception e) {
            System.err.println("Error retrieving material: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve material: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createMaterial(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("gradeSubjectId") Integer gradeSubjectId,
            @RequestParam(value = "material", required = false) MultipartFile materialFile,
            @RequestParam(value = "base64Content", required = false) String base64Content) {
        try {
            System.out.println("Creating material: " + title);
            System.out.println("Has file upload: " + (materialFile != null && !materialFile.isEmpty()));
            System.out.println("Has base64 content: " + (base64Content != null && !base64Content.isEmpty()));
            
            Materials material = new Materials();
            material.setTitle(title);
            material.setDescription(description);
            material.setGradeSubjectId(gradeSubjectId);

            // Handle MultipartFile upload (primary method)
            if (materialFile != null && !materialFile.isEmpty()) {
                try {
                    System.out.println("Processing file upload: " + materialFile.getOriginalFilename());
                    // Store the file bytes
                    material.setMaterial(materialFile.getBytes());
                    // Store the filename
                    material.setMaterialFile(materialFile.getOriginalFilename());
                    System.out.println("File processed successfully. Size: " + materialFile.getSize() + " bytes");
                } catch (Exception e) {
                    System.err.println("Error processing file upload: " + e.getMessage());
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(ResponseService.createErrorResponse("Failed to process file: " + e.getMessage()));
                }
            }
            // Handle Base64 content as fallback
            else if (base64Content != null && !base64Content.isEmpty()) {
                try {
                    System.out.println("Processing base64 content");
                    // Decode Base64 to byte array
                    byte[] fileBytes = Base64.getDecoder().decode(base64Content);
                    material.setMaterial(fileBytes);
                    // Note: Base64 method doesn't provide filename, would need separate parameter
                    System.out.println("Base64 content processed successfully. Size: " + fileBytes.length + " bytes");
                } catch (IllegalArgumentException e) {
                    System.err.println("Invalid Base64 content: " + e.getMessage());
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(ResponseService.createErrorResponse("Invalid Base64 content: " + e.getMessage()));
                }
            } else {
                System.out.println("No file content provided - creating material without file");
            }

            Materials createdMaterial = materialsService.createMaterial(material);
            System.out.println("Material created successfully with ID: " + createdMaterial.getMaterialId());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ResponseService.createSuccessResponse("Material created successfully", createdMaterial));
        } catch (Exception e) {
            System.err.println("Error creating material: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to create material: " + e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<?> getAllMaterials() {
        try {
            List<Map<String, Object>> materials = materialsService.getAllMaterials();
            if (materials.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No materials found", null));
            }
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Materials retrieved successfully", materials));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve materials: " + e.getMessage()));
        }
    }



    @PutMapping("/{id}")
    public ResponseEntity<?> updateMaterial(
            @PathVariable Integer id,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("gradeSubjectId") Integer gradeSubjectId,
            @RequestParam(value = "material", required = false) MultipartFile materialFile) {
        try {
            Materials materialDetails = new Materials();
            materialDetails.setTitle(title);
            materialDetails.setDescription(description);
            materialDetails.setGradeSubjectId(gradeSubjectId);

            // Handle file upload if provided
            if (materialFile != null && !materialFile.isEmpty()) {
                try {
                    // Store the file bytes
                    materialDetails.setMaterial(materialFile.getBytes());
                    // Store the filename
                    materialDetails.setMaterialFile(materialFile.getOriginalFilename());
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(ResponseService.createErrorResponse("Failed to process file: " + e.getMessage()));
                }
            }
            // If no file is provided, the service will keep the existing file

            Materials updatedMaterial = materialsService.updateMaterial(id, materialDetails);
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Material updated successfully", updatedMaterial));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to update material: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadMaterial(@PathVariable Integer id) {
        try {
            System.out.println("Download request for material ID: " + id);
            
            Optional<Materials> materialOpt = materialsService.getMaterialById(id);
            if (materialOpt.isEmpty()) {
                System.out.println("Material not found with id: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("Material not found with id: " + id));
            }

            Materials material = materialOpt.get();
            System.out.println("Material found: " + material.getTitle());
            System.out.println("Material file name: " + material.getMaterialFile());
            System.out.println("Material content size: " + (material.getMaterial() != null ? material.getMaterial().length : "null"));
            
            if (material.getMaterial() == null || material.getMaterial().length == 0) {
                System.out.println("No file content found for material: " + material.getTitle());
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("No file content found for this material"));
            }

            String filename = material.getMaterialFile();
            if (filename == null || filename.trim().isEmpty()) {
                System.out.println("No filename found for material: " + material.getTitle());
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("No filename found for this material"));
            }
            
            String contentType = getContentTypeFromFilename(filename);
            System.out.println("Serving file: " + filename + " with content type: " + contentType);

            return ResponseEntity.ok()
                    .header("Content-Type", contentType)
                    .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                    .body(material.getMaterial());
        } catch (Exception e) {
            System.err.println("Error downloading material: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to download material: " + e.getMessage()));
        }
    }

    private String getContentTypeFromFilename(String filename) {
        if (filename == null) return "application/octet-stream";

        String extension = "";
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0) {
            extension = filename.substring(lastDot + 1).toLowerCase();
        }

        switch (extension) {
            case "pdf": return "application/pdf";
            case "doc": return "application/msword";
            case "docx": return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls": return "application/vnd.ms-excel";
            case "xlsx": return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "ppt": return "application/vnd.ms-powerpoint";
            case "pptx": return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case "txt": return "text/plain";
            case "html": return "text/html";
            case "css": return "text/css";
            case "js": return "text/javascript";
            case "json": return "application/json";
            case "jpg":
            case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            case "gif": return "image/gif";
            case "svg": return "image/svg+xml";
            case "webp": return "image/webp";
            case "mp3": return "audio/mpeg";
            case "wav": return "audio/wav";
            case "mp4": return "video/mp4";
            case "avi": return "video/avi";
            case "mov": return "video/quicktime";
            case "zip": return "application/zip";
            case "rar": return "application/x-rar-compressed";
            case "7z": return "application/x-7z-compressed";
            default: return "application/octet-stream";
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMaterial(@PathVariable Integer id) {
        try {
            materialsService.deleteMaterial(id);
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Material deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to delete material: " + e.getMessage()));
        }
    }
    @GetMapping("/grade-subject")
    public ResponseEntity<?> getMaterialsByGradeAndSubject(
            @RequestParam Integer gradeId,
            @RequestParam Integer subjectId
    ) {
        try {
            List<Map<String, Object>> materials =
                    materialsService.getMaterialsByGradeAndSubject(gradeId, subjectId);
            if (materials.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No materials found", null));
            }
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Materials retrieved successfully", materials));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve materials: " + e.getMessage()));
        }
    }



}