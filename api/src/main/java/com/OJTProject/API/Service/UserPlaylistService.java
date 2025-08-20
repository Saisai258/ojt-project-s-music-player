package com.OJTProject.API.Service;

import java.util.List;
import java.util.Optional;

import com.OJTProject.API.entity.UserPlaylist;

public interface UserPlaylistService {
    List<UserPlaylist> getAllUserPlaylists();
    Optional<UserPlaylist> getUserPlaylistById(Integer id);
    UserPlaylist addUserPlaylist(UserPlaylist playlist);
    UserPlaylist updateUserPlaylist(Integer id, UserPlaylist playlist);
    void deleteUserPlaylist(Integer id);
}
