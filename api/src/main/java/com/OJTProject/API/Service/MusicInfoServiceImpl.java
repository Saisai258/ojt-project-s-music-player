package com.OJTProject.API.Service;

import com.OJTProject.API.Repo.MusicInfoRepository;
import com.OJTProject.API.dto.MusicInfoDTO;
import com.OJTProject.API.entity.MusicInfo;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MusicInfoServiceImpl implements MusicInfoService {

    @Autowired
    private MusicInfoRepository repo;

    public List<MusicInfoDTO> getAllMusicDTOs() {
        List<MusicInfo> musicList = repo.findAll();

        return musicList.stream().map(music -> {
            MusicInfoDTO dto = new MusicInfoDTO();
            dto.setMusicId(music.getMusicId());
            dto.setTitle(music.getTitle());
            dto.setArtist(music.getArtist());
            dto.setAlbum(music.getAlbum());

            if (music.getImage() != null) {
                dto.setImage("data:image/png;base64," + Base64.getEncoder().encodeToString(music.getImage()));
            }

            if (music.getAudioData() != null) {
                dto.setAudio("data:audio/mp3;base64," + Base64.getEncoder().encodeToString(music.getAudioData()));
            }

            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public MusicInfo addMusic(MusicInfo music) {
        return repo.save(music);
    }

    @Override
    public MusicInfo updateMusic(MusicInfo music) {
        if (music == null) {
            throw new IllegalArgumentException("Music or music ID cannot be null");
        }

        return repo.findById(music.getMusicId())
                .map(existing -> {
                    existing.setTitle(music.getTitle());
                    existing.setArtist(music.getArtist());
                    existing.setAlbum(music.getAlbum());
                    if (music.getImage() != null) {
                        existing.setImage(music.getImage());
                    }
                    if (music.getAudioData() != null) {
                        existing.setAudioData(music.getAudioData());
                    }
                    return repo.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Music not found with id: " + music.getMusicId()));
    }

    @Override
    public boolean deleteMusic(Integer id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public MusicInfo getMusicById(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid music ID");
        }
        
        return repo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Music not found with id: " + id));
    }

    @Override
    public MusicInfoDTO convertToDTO(MusicInfo music) {
        if (music == null) {
            return null;
        }
        
        MusicInfoDTO dto = new MusicInfoDTO();
        dto.setMusicId(music.getMusicId());
        dto.setTitle(music.getTitle());
        dto.setArtist(music.getArtist());
        dto.setAlbum(music.getAlbum());
        
        // Convert byte[] to Base64 encoded strings
        if (music.getImage() != null) {
            dto.setImage(Base64.getEncoder().encodeToString(music.getImage()));
        }
        
        if (music.getAudioData() != null) {
            dto.setAudio(Base64.getEncoder().encodeToString(music.getAudioData()));
        }
        
        return dto;
    }
}
