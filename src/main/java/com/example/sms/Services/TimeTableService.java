package com.example.sms.Services;

import com.example.sms.Models.TimeTable;
import com.example.sms.Models.SchoolClass;
import com.example.sms.Repositories.TimeTableRepository;
import com.example.sms.Repositories.SchoolClassRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TimeTableService {
    @Autowired
    private TimeTableRepository timeTableRepository;
    @Autowired
    private SchoolClassRepository schoolClassRepository;

    public List<TimeTable> getAllTimeTables() {
        return timeTableRepository.findAll();
    }

    public Optional<TimeTable> getTimeTableById(Integer id) {
        return timeTableRepository.findById(id);
    }

    public TimeTable createTimeTable(TimeTable timeTable) {
        return timeTableRepository.save(timeTable);
    }

    public TimeTable updateTimeTable(Integer id, TimeTable timeTableDetails) {
        TimeTable timeTable = timeTableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("TimeTable not found with id: " + id));
        timeTable.setClassEntity(timeTableDetails.getClassEntity());
        timeTable.setDayOfWeek(timeTableDetails.getDayOfWeek());
        timeTable.setTimeSlot(timeTableDetails.getTimeSlot());
        timeTable.setLocation(timeTableDetails.getLocation());
        timeTable.setGradeSubject(timeTableDetails.getGradeSubject());
        timeTable.setSessionType(timeTableDetails.getSessionType());
        return timeTableRepository.save(timeTable);
    }

    public void deleteTimeTable(Integer id) {
        timeTableRepository.deleteById(id);
    }

    public List<TimeTable> getWeeklyScheduleForClass(Integer classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found with id: " + classId));
        return timeTableRepository.findByClassEntityOrderByDayOfWeekAscTimeSlot_StartTimeAsc(schoolClass);
    }

    public Map<SchoolClass, List<TimeTable>> getWeeklyScheduleForAllClasses() {
    List<TimeTable> allTimeTables = timeTableRepository.findAllByOrderByClassEntity_ClassNameAscDayOfWeekAscTimeSlot_StartTimeAsc();

    return allTimeTables.stream()
            .collect(Collectors.groupingBy(TimeTable::getClassEntity, LinkedHashMap::new, Collectors.toList()));
}

    public List<TimeTable> createTimeTableBatch(List<TimeTable> timeTables) {
        return timeTableRepository.saveAll(timeTables);
    }

} 