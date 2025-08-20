package com.OJTProject.API.Service;

import java.util.List;
import com.OJTProject.API.entity.UserLiked;
import com.OJTProject.API.dto.UserLikedIdsDTO;

public interface UserLikedService {
    List<UserLikedIdsDTO> getAllLikedIds();  // return DTO list
    UserLiked addLiked(UserLiked liked);
    void removeLiked(Integer likedId);
}
