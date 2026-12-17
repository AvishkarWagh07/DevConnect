package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // every project owned by one developer, handy for the owner's profile page
    List<Project> findByOwnerDeveloperId(Long developerId);

    // skill search across the tech stack, entity names in jpql not table names
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> getProjectsBySkill(@Param("skillName") String skillName);

    // a developer can't be the owner of two projects with the same title
    boolean existsByProjectTitleAndOwnerDeveloperId(String projectTitle, Long developerId);

    boolean existsByProjectTitleAndOwnerDeveloperIdAndProjectIdNot(String projectTitle, Long developerId, Long projectId);

}
