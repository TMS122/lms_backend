package com.example.sms.Controllers;

import com.example.sms.Models.SchoolClass;
import com.example.sms.Models.TimeTable;
import com.example.sms.Services.TimeTableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/time-tables")
@CrossOrigin(origins = "*")
public class TimeTableController {
    @Autowired
    private TimeTableService timeTableService;

    @GetMapping
    public List<TimeTable> getAllTimeTables() {
        return timeTableService.getAllTimeTables();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TimeTable> getTimeTableById(@PathVariable Integer id) {
        Optional<TimeTable> timeTable = timeTableService.getTimeTableById(id);
        return timeTable.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/weekly-schedule/{classId}")
    public ResponseEntity<List<TimeTable>> getWeeklyScheduleForClass(@PathVariable Integer classId) {
        List<TimeTable> schedule = timeTableService.getWeeklyScheduleForClass(classId);
        return ResponseEntity.ok(schedule);
    }

    @PostMapping
    public ResponseEntity<TimeTable> createTimeTable(@RequestBody TimeTable timeTable) {
        TimeTable created = timeTableService.createTimeTable(timeTable);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TimeTable> updateTimeTable(@PathVariable Integer id, @RequestBody TimeTable timeTable) {
        TimeTable updated = timeTableService.updateTimeTable(id, timeTable);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTimeTable(@PathVariable Integer id) {
        timeTableService.deleteTimeTable(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/batch")
    public ResponseEntity<List<TimeTable>> createTimeTableBatch(@RequestBody List<TimeTable> timeTables) {
        try {
            if (timeTables == null || timeTables.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            System.out.println("Received batch request with " + timeTables.size() + " entries");
            for (TimeTable tt : timeTables) {
                System.out.println("Entry: " + tt.getDayOfWeek() + " - " + 
                    (tt.getClassEntity() != null ? tt.getClassEntity().getClassId() : "null") + " - " +
                    (tt.getTimeSlot() != null ? tt.getTimeSlot().getTimeSlotId() : "null"));
            }
            
            List<TimeTable> created = timeTableService.createTimeTableBatch(timeTables);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            System.err.println("Error in batch creation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint() {
        return ResponseEntity.ok("TimeTable controller is working!");
    }

    @GetMapping("/weekly")
    public ResponseEntity<Map<String, List<TimeTable>>> getWeeklyScheduleForAllClasses() {
        Map<SchoolClass, List<TimeTable>> grouped = timeTableService.getWeeklyScheduleForAllClasses();

        // Format response using class name (or classId + name for uniqueness)
        Map<String, List<TimeTable>> response = new LinkedHashMap<>();
        for (Map.Entry<SchoolClass, List<TimeTable>> entry : grouped.entrySet()) {
            SchoolClass cls = entry.getKey();
            String classKey = cls.getClassName(); // or cls.getClassId() + "-" + cls.getClassName()
            response.put(classKey, entry.getValue());
        }

        return ResponseEntity.ok(response);
    }
} 