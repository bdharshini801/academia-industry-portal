
package com.portal.academia.repository;

import com.portal.academia.entity.StudentSkill;
import com.portal.academia.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentSkillRepository extends JpaRepository<StudentSkill, Long> {

    List<StudentSkill> findByUser(User user);

    void deleteByUserAndSkillName(User user, String skillName);

}
