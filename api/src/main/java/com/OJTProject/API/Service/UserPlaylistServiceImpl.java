package com.OJTProject.API.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.OJTProject.API.Repo.UserPlaylistRepository;
import com.OJTProject.API.entity.UserPlaylist;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class UserPlaylistServiceImpl implements UserPlaylistService {

    @Autowired
    private UserPlaylistRepository repo;

    @Override
    public List<UserPlaylist> getAllUserPlaylists() {
        return repo.findAll();
    }

    @Override
    public Optional<UserPlaylist> getUserPlaylistById(Integer id) {
        return repo.findById(id);
    }

    @Override
    public UserPlaylist addUserPlaylist(UserPlaylist playlist) {
        return repo.save(playlist);
    }

    @Override
    public UserPlaylist updateUserPlaylist(Integer id, UserPlaylist playlist) {
        Optional<UserPlaylist> existing = repo.findById(id);
        if (existing.isPresent()) {
            UserPlaylist toUpdate = existing.get();
            toUpdate.setFolder(playlist.getFolder());
            toUpdate.setMusic(playlist.getMusic());
            return repo.save(toUpdate);
        } else {
            // Could throw an exception or return null, depending on your error handling
            return null;
        }
    }

    @Override
    public void deleteUserPlaylist(Integer id) {
        repo.deleteById(id);
    }
}
