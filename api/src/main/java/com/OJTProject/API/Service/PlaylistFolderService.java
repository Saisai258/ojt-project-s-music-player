package com.OJTProject.API.Service;

import java.util.List;

import com.OJTProject.API.dto.PlaylistFolderDTO;
import com.OJTProject.API.entity.PlaylistFolder;

public interface PlaylistFolderService {
    List<PlaylistFolderDTO> getAllFolders();
    PlaylistFolder addFolder(PlaylistFolder folder);
    void removeFolder(Integer folderId); 
}

