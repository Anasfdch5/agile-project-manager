package com.ensa.agile.service;

import com.ensa.agile.dto.EpicRequestDTO;
import com.ensa.agile.dto.EpicResponseDTO;

import java.util.List;

public interface EpicService {

    EpicResponseDTO createEpic(Long projectId, EpicRequestDTO request);

    List<EpicResponseDTO> getEpicsByProject(Long projectId);

    EpicResponseDTO getEpicById(Long epicId);

    EpicResponseDTO updateEpic(Long epicId, EpicRequestDTO request);

    void deleteEpic(Long epicId);
}
