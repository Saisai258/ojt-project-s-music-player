package com.OJTProject.API.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.OJTProject.API.Repo.UserFavoriteRepository;
import com.OJTProject.API.dto.UserFavoriteIdsDTO;
import com.OJTProject.API.entity.UserFavorite;

@Service
public class UserFavoriteServiceImpl implements UserFavoriteService {

    @Autowired
    private UserFavoriteRepository repo;

    @Override
    public List<UserFavoriteIdsDTO> getAllFavoriteIds() {
        return repo.findAll()
                   .stream()
                   .map(fav -> new UserFavoriteIdsDTO(
                       fav.getUser().getUserId(),
                       fav.getMusic().getMusicId()
                   ))
                   .collect(Collectors.toList());
    }

    @Override
    public UserFavorite addFavorite(UserFavorite favorite) {
        return repo.save(favorite);
    }

    @Override
    public void removeFavorite(Integer favoriteId) {
        repo.deleteById(favoriteId);
    }
}
