package com.example.sms.Services;

import com.example.sms.Models.Materials;
import com.example.sms.Repositories.MaterialsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class MaterialService {

    @Autowired
    private MaterialsRepository repo;

    // Create operation
    public Materials createMaterial(Materials material) {
        return repo.save(material);
    }

    // Read operations
    public List<Map<String, Object>> getAllMaterials() {
        return repo.getAll();
    }

    public Optional<Materials> getMaterialById(Integer id) {
        return repo.findById(id);
    }

    // Update operation
    public Materials updateMaterial(Integer id, Materials materialDetails) {
        Materials material = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Material not found with id: " + id));

        material.setTitle(materialDetails.getTitle());
        material.setDescription(materialDetails.getDescription());
        material.setGradeSubjectId(materialDetails.getGradeSubjectId());
        
        // Update material file and bytes only if provided (new file uploaded)
        if (materialDetails.getMaterialFile() != null && materialDetails.getMaterial() != null) {
            material.setMaterialFile(materialDetails.getMaterialFile());
            material.setMaterial(materialDetails.getMaterial());
        }
        // If no new file is provided, keep the existing file and bytes

        return repo.save(material);
    }

    // Delete operations
    public void deleteMaterial(Integer id) {
        Materials material = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Material not found with id: " + id));
        repo.delete(material);
    }

    public void deleteAllMaterials() {
        repo.deleteAll();
    }
    public List<Map<String, Object>> getMaterialsByGradeAndSubject(
            Integer gradeId, Integer subjectId
    ){
        return repo.getMaterialsByGradeAndSubject(gradeId, subjectId);
    }
}