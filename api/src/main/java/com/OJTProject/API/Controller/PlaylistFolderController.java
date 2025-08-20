package com.OJTProject.API.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.OJTProject.API.Service.PlaylistFolderService;
import com.OJTProject.API.dto.PlaylistFolderDTO;
import com.OJTProject.API.entity.PlaylistFolder;
import com.OJTProject.API.entity.User;

@RestController
@RequestMapping("/playlist-folder")
public class PlaylistFolderController {

    @Autowired
    private PlaylistFolderService folderService;

    @GetMapping("/all")
    public List<PlaylistFolderDTO> getAllFolders() {
        return folderService.getAllFolders();
    }

    @PostMapping(value = "/add", consumes = "multipart/form-data")
    public PlaylistFolder addFolder(
        @RequestParam("folder_name") String folderName,
        @RequestParam("user_id") Integer userId
    ) {
        PlaylistFolder folder = new PlaylistFolder();
        folder.setFolderName(folderName);

        User user = new User();
        user.setUserId(userId);
        folder.setUser(user);

        return folderService.addFolder(folder);
    }

    @DeleteMapping("/remove/{id}")
    public void removeFolder(@PathVariable("id") Integer folderId) {
        folderService.removeFolder(folderId);
    }
}
