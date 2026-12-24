package com.ensa.agile.service;

import com.ensa.agile.dto.ProjectMemberRequestDTO;
import com.ensa.agile.dto.ProjectMemberResponseDTO;

import java.util.List;

public interface ProjectMemberService {

    AddOrUpdateMemberResult addOrUpdateMember(
            Long projectId,
            ProjectMemberRequestDTO request
    );

    List<ProjectMemberResponseDTO> getMembersByProject(Long projectId);

    void removeMember(Long projectId, Long memberId);

    record AddOrUpdateMemberResult(
            ProjectMemberResponseDTO member,
            boolean created
    ) {
    }
}