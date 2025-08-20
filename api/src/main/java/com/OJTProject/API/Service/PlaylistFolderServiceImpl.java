package com.OJTProject.API.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.OJTProject.API.Repo.PlaylistFolderRepository;
import com.OJTProject.API.dto.PlaylistFolderDTO;
import com.OJTProject.API.entity.PlaylistFolder;

@Service
public class PlaylistFolderServiceImpl implements PlaylistFolderService {

    @Autowired
    private PlaylistFolderRepository repo;

    @Override
    public List<PlaylistFolderDTO> getAllFolders() {
        return repo.findAll()
                   .stream()
                   .map(folder -> new PlaylistFolderDTO(
                	   folder.getFolderId(),
                       folder.getFolderName(),
                       folder.getUser().getUserId()
                   ))
                   .collect(Collectors.toList());
    }

    @Override
    public PlaylistFolder addFolder(PlaylistFolder folder) {
        return repo.save(folder);
    }

    @Override
    public void removeFolder(Integer folderId) {
        repo.deleteById(folderId); // ✅ DELETE by ID
    }
}
