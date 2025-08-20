package com.OJTProject.API.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.OJTProject.API.Repo.UserLikedRepository;
import com.OJTProject.API.entity.UserLiked;
import com.OJTProject.API.dto.UserLikedIdsDTO;

@Service
public class UserLikedServiceImpl implements UserLikedService {

    @Autowired
    private UserLikedRepository repo;

    @Override
    public List<UserLikedIdsDTO> getAllLikedIds() {
        return repo.findAll()
                   .stream()
                   .map(like -> new UserLikedIdsDTO(
                	        like.getUser().getUserId(),
                	        like.getMusic().getMusicId()
                   ))
                   .collect(Collectors.toList());
    }


    @Override
    public UserLiked addLiked(UserLiked liked) {
        return repo.save(liked);
    }

    @Override
    public void removeLiked(Integer likedId) {
        repo.deleteById(likedId);
    }
}
