package com.example.sms.Repositories;

import com.example.sms.Models.TimeTable;
import com.example.sms.Models.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimeTableRepository extends JpaRepository<TimeTable, Integer> {

    List<TimeTable> findByClassEntityOrderByDayOfWeekAscTimeSlot_StartTimeAsc(SchoolClass classEntity);

    List<TimeTable> findAllByOrderByClassEntity_ClassNameAscDayOfWeekAscTimeSlot_StartTimeAsc();
    
} 