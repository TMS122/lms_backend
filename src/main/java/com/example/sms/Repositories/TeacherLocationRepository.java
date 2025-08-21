package com.example.sms.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.sms.DTO.LocationTeacherCount;
import com.example.sms.Models.TeacherLocation;
import java.util.List;
public interface TeacherLocationRepository extends JpaRepository<TeacherLocation, Integer> {
    

          @Query("SELECT tl.location.locationName AS locationName, COUNT(tl.teacher.teacherId) AS teacherCount " +
           "FROM TeacherLocation tl GROUP BY tl.location.locationName")
    List<LocationTeacherCount> countTeachersPerLocation();
}
