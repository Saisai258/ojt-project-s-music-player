package com.OJTProject.API.Service;

import com.OJTProject.API.dto.MusicInfoDTO;
import com.OJTProject.API.entity.MusicInfo;

import java.util.List;

public interface MusicInfoService {
	List<MusicInfoDTO> getAllMusicDTOs();
    MusicInfo addMusic(MusicInfo music);
    MusicInfo updateMusic(MusicInfo music);
    boolean deleteMusic(Integer id);
	MusicInfo getMusicById(Integer id);
	MusicInfoDTO convertToDTO(MusicInfo updated);
}
