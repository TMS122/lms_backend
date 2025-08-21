package com.example.sms.Controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.sms.Models.Certificate;
import com.example.sms.Services.CertificateService;
import com.example.sms.Services.ResponseService;

@RestController
@RequestMapping("/api/v1/certificates")
@CrossOrigin(origins = "*")
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private ResponseService responseService;

    // Get all certificates
    @GetMapping
    public ResponseEntity<?> getAllCertificates() {
        try {
            System.out.println("GET /api/v1/certificates - Fetching all certificates");
            List<Certificate> certificates = certificateService.getAllCertificates();
            System.out.println("Found " + certificates.size() + " certificates");
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificates retrieved successfully" , certificates));
        } catch (Exception e) {
            System.err.println("Error fetching certificates: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch certificates: " + e.getMessage()));
        }
    }

    // Get certificate by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCertificateById(@PathVariable Integer id) {
        try {
            System.out.println("GET /api/v1/certificates/" + id + " - Fetching certificate by ID");
            Certificate certificate = certificateService.getCertificateById(id);
            if (certificate != null) {
                System.out.println("Certificate found: " + certificate);
                return ResponseEntity.ok(responseService.createSuccessResponse( "Certificate retrieved successfully" , certificate));
            } else {
                System.out.println("Certificate not found with ID: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(responseService.createErrorResponse("Certificate not found with id: " + id));
            }
        } catch (Exception e) {
            System.err.println("Error fetching certificate by ID: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch certificate: " + e.getMessage()));
        }
    }

    // Get certificate by student ID
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getCertificateByStudentId(@PathVariable Integer studentId) {
        try {
            System.out.println("GET /api/v1/certificates/student/" + studentId + " - Fetching certificate by student ID");
            Certificate certificate = certificateService.getCertificateByStudentId(studentId);
            if (certificate != null) {
                System.out.println("Certificate found for student: " + certificate);
                return ResponseEntity.ok(responseService.createSuccessResponse( "Certificate retrieved successfully" , certificate));
            } else {
                System.out.println("No certificate found for student ID: " + studentId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(responseService.createErrorResponse("No certificate found for student with id: " + studentId));
            }
        } catch (Exception e) {
            System.err.println("Error fetching certificate by student ID: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch certificate: " + e.getMessage()));
        }
    }

    // Get certificates by status
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getCertificatesByStatus(@PathVariable String status) {
        try {
            System.out.println("GET /api/v1/certificates/status/" + status + " - Fetching certificates by status");
            List<Certificate> certificates = certificateService.getCertificatesByStatus(status);
            System.out.println("Found " + certificates.size() + " certificates with status: " + status);
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificates retrieved successfully" , certificates));
        } catch (Exception e) {
            System.err.println("Error fetching certificates by status: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch certificates: " + e.getMessage()));
        }
    }

    // Create new certificate
    @PostMapping
    public ResponseEntity<?> createCertificate(@RequestBody Certificate certificate) {
        try {
            System.out.println("POST /api/v1/certificates - Creating new certificate");
            System.out.println("Certificate data: " + certificate);
            Certificate createdCertificate = certificateService.createCertificate(certificate);
            System.out.println("Certificate created successfully: " + createdCertificate);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(responseService.createSuccessResponse( "Certificate created successfully" ,  createdCertificate));
        } catch (RuntimeException e) {
            System.err.println("Business logic error creating certificate: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(responseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            System.err.println("Error creating certificate: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to create certificate: " + e.getMessage()));
        }
    }

    // Update certificate
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCertificate(@PathVariable Integer id, @RequestBody Certificate certificate) {
        try {
            System.out.println("PUT /api/v1/certificates/" + id + " - Updating certificate");
            System.out.println("Update data: " + certificate);
            Certificate updatedCertificate = certificateService.updateCertificate(id, certificate);
            System.out.println("Certificate updated successfully: " + updatedCertificate);
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificate updated successfully" , updatedCertificate));
        } catch (RuntimeException e) {
            System.err.println("Business logic error updating certificate: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(responseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            System.err.println("Error updating certificate: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to update certificate: " + e.getMessage()));
        }
    }

    // Delete certificate
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCertificate(@PathVariable Integer id) {
        try {
            System.out.println("DELETE /api/v1/certificates/" + id + " - Deleting certificate");
            certificateService.deleteCertificate(id);
            System.out.println("Certificate deleted successfully with ID: " + id);
            return ResponseEntity.ok(responseService.createSuccessResponse("Certificate deleted successfully" , id));
        } catch (RuntimeException e) {
            System.err.println("Business logic error deleting certificate: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(responseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            System.err.println("Error deleting certificate: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to delete certificate: " + e.getMessage()));
        }
    }

    // Generate certificate (change status to Generated)
    @PutMapping("/{id}/generate")
    public ResponseEntity<?> generateCertificate(@PathVariable Integer id) {
        try {
            System.out.println("PUT /api/v1/certificates/" + id + "/generate - Generating certificate");
            Certificate certificate = certificateService.generateCertificate(id);
            System.out.println("Certificate generated successfully: " + certificate);
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificate generated successfully" , certificate));
        } catch (RuntimeException e) {
            System.err.println("Business logic error generating certificate: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(responseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            System.err.println("Error generating certificate: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to generate certificate: " + e.getMessage()));
        }
    }

    // Cancel certificate (change status to Cancelled)
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelCertificate(@PathVariable Integer id) {
        try {
            System.out.println("PUT /api/v1/certificates/" + id + "/cancel - Cancelling certificate");
            Certificate certificate = certificateService.cancelCertificate(id);
            System.out.println("Certificate cancelled successfully: " + certificate);
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificate cancelled successfully" , certificate));
        } catch (RuntimeException e) {
            System.err.println("Business logic error cancelling certificate: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(responseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            System.err.println("Error cancelling certificate: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to cancel certificate: " + e.getMessage()));
        }
    }

    // Reactivate certificate (change status back to Pending)
    @PutMapping("/{id}/reactivate")
    public ResponseEntity<?> reactivateCertificate(@PathVariable Integer id) {
        try {
            System.out.println("PUT /api/v1/certificates/" + id + "/reactivate - Reactivating certificate");
            Certificate certificate = certificateService.reactivateCertificate(id);
            System.out.println("Certificate reactivated successfully: " + certificate);
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificate reactivated successfully" ,  certificate));
        } catch (RuntimeException e) {
            System.err.println("Business logic error reactivating certificate: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(responseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            System.err.println("Error reactivating certificate: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to reactivate certificate: " + e.getMessage()));
        }
    }

    // Get certificate statistics
    @GetMapping("/statistics")
    public ResponseEntity<?> getCertificateStatistics() {
        try {
            System.out.println("GET /api/v1/certificates/statistics - Fetching certificate statistics");
            List<Map<String, Object>> statistics = certificateService.getCertificateStatistics();
            System.out.println("Certificate statistics retrieved successfully");
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificate statistics retrieved successfully" , statistics));
        } catch (Exception e) {
            System.err.println("Error fetching certificate statistics: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch statistics: " + e.getMessage()));
        }
    }

    // Get certificates with student details
    @GetMapping("/details")
    public ResponseEntity<?> getCertificatesWithStudentDetails() {
        try {
            System.out.println("GET /api/v1/certificates/details - Fetching certificates with student details");
            List<Map<String, Object>> certificates = certificateService.getCertificatesWithStudentDetails();
            System.out.println("Found " + certificates.size() + " certificates with details");
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificates retrieved successfully" , certificates));
        } catch (Exception e) {
            System.err.println("Error fetching certificates with details: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch certificate details: " + e.getMessage()));
        }
    }

    // Get certificates by grade
    @GetMapping("/grade/{gradeId}")
    public ResponseEntity<?> getCertificatesByGrade(@PathVariable Integer gradeId) {
        try {
            System.out.println("GET /api/v1/certificates/grade/" + gradeId + " - Fetching certificates by grade");
            List<Map<String, Object>> certificates = certificateService.getCertificatesByGrade(gradeId);
            System.out.println("Found " + certificates.size() + " certificates for grade ID: " + gradeId);
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificates retrieved successfully" , certificates));
        } catch (Exception e) {
            System.err.println("Error fetching certificates by grade: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch certificates: " + e.getMessage()));
        }
    }

    // Get pending certificates count
    @GetMapping("/pending/count")
    public ResponseEntity<?> getPendingCertificatesCount() {
        try {
            System.out.println("GET /api/v1/certificates/pending/count - Fetching pending certificates count");
            Integer count = certificateService.getPendingCertificatesCount();
            System.out.println("Pending certificates count: " + count);
            return ResponseEntity.ok(responseService.createSuccessResponse( "Pending certificates count retrieved successfully" , count));
        } catch (Exception e) {
            System.err.println("Error fetching pending certificates count: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch count: " + e.getMessage()));
        }
    }

    // Get certificates by date range
    @GetMapping("/date-range")
    public ResponseEntity<?> getCertificatesByDateRange(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        try {
            System.out.println("GET /api/v1/certificates/date-range - Fetching certificates from " + startDate + " to " + endDate);
            List<Map<String, Object>> certificates = certificateService.getCertificatesByDateRange(startDate, endDate);
            System.out.println("Found " + certificates.size() + " certificates in date range");
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificates retrieved successfully" , certificates));
        } catch (Exception e) {
            System.err.println("Error fetching certificates by date range: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch certificates: " + e.getMessage()));
        }
    }

    // Get monthly certificate report
    @GetMapping("/reports/monthly")
    public ResponseEntity<?> getMonthlyCertificateReport() {
        try {
            System.out.println("GET /api/v1/certificates/reports/monthly - Fetching monthly certificate report");
            List<Map<String, Object>> report = certificateService.getMonthlyCertificateReport();
            System.out.println("Monthly report retrieved successfully");
            return ResponseEntity.ok(responseService.createSuccessResponse( "Monthly report retrieved successfully" , report));
        } catch (Exception e) {
            System.err.println("Error fetching monthly certificate report: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to fetch report: " + e.getMessage()));
        }
    }

    // Bulk create certificates for students
    @PostMapping("/bulk/students")
    public ResponseEntity<?> createCertificatesForStudents(@RequestBody List<Integer> studentIds) {
        try {
            System.out.println("POST /api/v1/certificates/bulk/students - Creating certificates for " + studentIds.size() + " students");
            List<Certificate> certificates = certificateService.createCertificatesForStudents(studentIds);
            System.out.println("Created " + certificates.size() + " certificates successfully");
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(responseService.createSuccessResponse( "Certificates created successfully" , certificates));
        } catch (Exception e) {
            System.err.println("Error creating bulk certificates: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to create certificates: " + e.getMessage()));
        }
    }

    // Bulk update certificate status
    @PutMapping("/bulk/status")
    public ResponseEntity<?> updateCertificatesStatus(
            @RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Integer> certificateIds = (List<Integer>) request.get("certificateIds");
            String status = (String) request.get("status");
            
            System.out.println("PUT /api/v1/certificates/bulk/status - Updating " + certificateIds.size() + " certificates to status: " + status);
            List<Certificate> certificates = certificateService.updateCertificatesStatus(certificateIds, status);
            System.out.println("Updated " + certificates.size() + " certificates successfully");
            return ResponseEntity.ok(responseService.createSuccessResponse( "Certificates updated successfully" , certificates));
        } catch (Exception e) {
            System.err.println("Error updating bulk certificate status: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(responseService.createErrorResponse("Failed to update certificates: " + e.getMessage()));
        }
    }
}
