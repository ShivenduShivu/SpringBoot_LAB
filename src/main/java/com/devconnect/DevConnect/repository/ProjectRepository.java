package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Duplicate rule: one owner cannot have two projects with the same title
    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(String projectTitle, Long ownerId);

    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(String projectTitle, Long ownerId, Long projectId);

    // Skill search over the project's tech stack
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findBySkillName(@Param("skillName") String skillName);

    // Projects a developer owns or is a member of
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
