package com.example.sms.Services;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.sms.Models.*;
import com.example.sms.Repositories.*;

@Service
public class DegreeService {

    @Autowired
    private DegreeRepository degreeRepository;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private ProjectRepository projectRepository;

    public Degree createDegree(Degree degree) {
        return degreeRepository.save(degree);
    }

    public Optional<Degree> getDegreeById(Integer id) {
        Optional<Degree> degreeOpt = degreeRepository.findById(id);
        degreeOpt.ifPresent(this::loadReferenceObject);
        return degreeOpt;
    }

    public List<Degree> getAllDegrees() {
        List<Degree> degrees = degreeRepository.findAll();
        degrees.forEach(this::loadReferenceObject);
        return degrees;
    }

    public Degree updateDegree(Integer id, Degree updatedDegree) {
        return degreeRepository.findById(id).map(degree -> {
            degree.setReferenceId(updatedDegree.getReferenceId());
            degree.setStudent(updatedDegree.getStudent());
            degree.setDegree(updatedDegree.getDegree());
            degree.setValue(updatedDegree.getValue());
            degree.setType(updatedDegree.getType());
            Degree savedDegree = degreeRepository.save(degree);
            loadReferenceObject(savedDegree);
            return savedDegree;
        }).orElseThrow(() -> new RuntimeException("Degree not found with id: " + id));
    }

    public List<Degree> findRecentDegreesByStudentId(int id) {
        List<Degree> degrees = degreeRepository.findRecentDegreesByStudentId(id);
        degrees.forEach(this::loadReferenceObject);
        return degrees;
    }

    public List<Degree> findByStudentStudentId(int id) {
        List<Degree> degrees = degreeRepository.findByStudentStudentId(id);
        degrees.forEach(this::loadReferenceObject);
        return degrees;
    }

    private void loadReferenceObject(Degree degree) {
        switch(degree.getType()) {
            case "Exam":
                examRepository.findById(degree.getReferenceId())
                        .ifPresent(degree::setReferenceObject);
                break;
            case "Assignment":
                assignmentRepository.findById(degree.getReferenceId())
                        .ifPresent(degree::setReferenceObject);
                break;
            case "Project":
                projectRepository.findById(degree.getReferenceId())
                        .ifPresent(degree::setReferenceObject);
                break;
        }
    }
    public List<Map<String, Object>> getRecentDegreesMobile(Integer id){
        return degreeRepository.getRecentDegreesMobile(id);
    }
    public List<Map<String, Object>> getDegreesForStudent(Integer id){
        return degreeRepository.getDegreesForStudent(id);
    }
    public List<Map<String, Object>> getDegreesByStudentAndSubjectID(
            Integer userId, Integer subjectId
    ){return degreeRepository.getDegreesByStudentAndSubjectID(userId, subjectId);}
}