package com.OJTProject.API.Service;

import java.util.List;
import com.OJTProject.API.dto.UserFavoriteIdsDTO;
import com.OJTProject.API.entity.UserFavorite;

public interface UserFavoriteService {
    List<UserFavoriteIdsDTO> getAllFavoriteIds();
    UserFavorite addFavorite(UserFavorite favorite);
    void removeFavorite(Integer favoriteId);
}
