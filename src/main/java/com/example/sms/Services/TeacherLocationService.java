package com.example.sms.Services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.DTO.LocationTeacherCount;
import com.example.sms.Models.TeacherLocation;
import com.example.sms.Repositories.TeacherLocationRepository;

@Service
public class TeacherLocationService {
    @Autowired
    private TeacherLocationRepository repo;
    public List<TeacherLocation> getAll(){
        return repo.findAll();
    }
    public Optional<TeacherLocation> getById(Integer id){
        return repo.findById(id);
    }
    public TeacherLocation add(TeacherLocation loc){
        return repo.save(loc);
    }
  public TeacherLocation edit(Integer id, TeacherLocation updatedLocation) {
        return repo.findById(id)
            .map(existingLocation -> {
                // Update only the fields that are provided in the updatedLocation
                if (updatedLocation.getLocation() != null) {
                    existingLocation.setLocation(updatedLocation.getLocation());
                }
                if (updatedLocation.getTeacher() != null) {
                    existingLocation.setTeacher(updatedLocation.getTeacher());
                }
                return repo.save(existingLocation);
            })
            .orElse(null); // Return null if not found
    }
    
    public boolean delete(Integer id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            return true;
        }
        return false;
    }
    
    List<LocationTeacherCount> countTeachersPerLocation(){
        return repo.countTeachersPerLocation();
    }
}
