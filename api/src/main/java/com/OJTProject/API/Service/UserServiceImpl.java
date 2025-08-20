package com.OJTProject.API.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.OJTProject.API.Repo.PlaylistFolderRepository;
import com.OJTProject.API.Repo.UserFavoriteRepository;
import com.OJTProject.API.Repo.UserLikedRepository;
import com.OJTProject.API.Repo.UserPlaylistRepository;
import com.OJTProject.API.Repo.UserRepository;
import com.OJTProject.API.entity.User;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PlaylistFolderRepository playlistFolderRepository;
    
    @Autowired
    private UserPlaylistRepository userPlaylistRepository;
    
    @Autowired
    private UserFavoriteRepository userFavoriteRepository;
    
    @Autowired
    private UserLikedRepository userLikedRepository;
    
    @Override
    public boolean delete(int userId) {
        // First delete all dependent entities
        userPlaylistRepository.deleteByUserId(userId);
        userFavoriteRepository.deleteByUserId(userId);
        userLikedRepository.deleteByUserId(userId);
        playlistFolderRepository.deleteByUserId(userId);
        
        // Then delete the user
        userRepository.deleteById(userId);
        return true;
    }

    @Override
    public List<User> getAll() {
        return userRepository.findAll();
    }

    @Override
    public User getById(int id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(User new_user) {
        userRepository.save(new_user);
        return true;
    }

    @Override
    public boolean update(User updatedUser) {
        if (userRepository.existsById(updatedUser.getUserId())) {
            userRepository.save(updatedUser);
            return true;
        }
        return false;
    }


    @Override
    public User loginCheck(String email, String pwd) {
        return userRepository.findByEmailAndPassword(email, pwd);
    }
}
