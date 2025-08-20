package com.OJTProject.API.Controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OJTProject.API.Service.UserPlaylistService;
import com.OJTProject.API.entity.MusicInfo;
import com.OJTProject.API.entity.PlaylistFolder;
import com.OJTProject.API.entity.UserPlaylist;

@RestController
@RequestMapping("/user-playlist")
public class UserPlaylistController {

    @Autowired
    private UserPlaylistService playlistService;

    // Get all playlists
    @GetMapping("/all")
    public List<UserPlaylist> getAllUserPlaylists() {
        return playlistService.getAllUserPlaylists();
    }

    // Get playlist by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserPlaylist> getUserPlaylistById(@PathVariable Integer id) {
        Optional<UserPlaylist> playlist = playlistService.getUserPlaylistById(id);
        return playlist.map(ResponseEntity::ok)
                       .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Add UserPlaylist (form-data, only IDs)
    @PostMapping(value = "/add", 	consumes = "multipart/form-data")
    public UserPlaylist addUserPlaylist(
            @RequestParam("folder_id") Integer folderId,
            @RequestParam("music_id") Integer musicId) {

        UserPlaylist playlist = new UserPlaylist();

        PlaylistFolder folder = new PlaylistFolder();
        folder.setFolderId(folderId);
        playlist.setFolder(folder);

        MusicInfo music = new MusicInfo();
        music.setMusicId(musicId);
        playlist.setMusic(music);

        return playlistService.addUserPlaylist(playlist);
    }

    // Update UserPlaylist by ID (form-data)
    @PutMapping(value = "/update/{id}", consumes = "multipart/form-data")
    public UserPlaylist updateUserPlaylist(
            @PathVariable Integer id,		
            @RequestParam("folder_id") Integer folderId,
            @RequestParam("music_id") Integer musicId) {

        UserPlaylist playlist = new UserPlaylist();
        playlist.setPlaylistId(id);

        PlaylistFolder folder = new PlaylistFolder();
        folder.setFolderId(folderId);
        playlist.setFolder(folder);

        MusicInfo music = new MusicInfo();
        music.setMusicId(musicId);
        playlist.setMusic(music);

        return playlistService.addUserPlaylist(playlist);  // assuming addUserPlaylist will handle save/update
    }

    // Delete playlist by ID
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteUserPlaylist(@PathVariable Integer id) {
        Optional<UserPlaylist> playlist = playlistService.getUserPlaylistById(id);
        if (playlist.isPresent()) {
            playlistService.deleteUserPlaylist(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
