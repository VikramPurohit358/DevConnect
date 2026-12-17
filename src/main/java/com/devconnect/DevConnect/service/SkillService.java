package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequest;
import com.devconnect.DevConnect.dto.skill.SkillResponse;

import java.util.List;

public interface SkillService {
    SkillResponse createSkill(CreateSkillRequest request);
    List<SkillResponse> getAllSkills();
    SkillResponse getSkillById(Long id);
}
