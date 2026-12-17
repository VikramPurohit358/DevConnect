package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByProjectTitleIgnoreCaseAndOwnerId(String projectTitle, Long ownerId);

    boolean existsByProjectTitleIgnoreCaseAndOwnerIdAndProjectIdNot(String projectTitle, Long ownerId, Long projectId);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s WHERE LOWER(s) = LOWER(:skillName)")
    List<Project> findBySkill(@Param("skillName") String skillName);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m WHERE p.ownerId = :developerId OR m = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
