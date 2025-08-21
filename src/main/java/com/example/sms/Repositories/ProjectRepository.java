package com.example.sms.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.sms.Models.Project;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface ProjectRepository extends JpaRepository<Project, Integer>{
    
    @Query(value="""
            SELECT *
            FROM projects
            WHERE lower(status) ILIKE 'inprogress'
            """, nativeQuery=true)
            List<Project> getByStatus();
}
