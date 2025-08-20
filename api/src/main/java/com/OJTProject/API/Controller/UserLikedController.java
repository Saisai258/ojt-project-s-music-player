package com.OJTProject.API.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OJTProject.API.Service.UserLikedService;
import com.OJTProject.API.entity.MusicInfo;
import com.OJTProject.API.entity.User;
import com.OJTProject.API.entity.UserLiked;
import com.OJTProject.API.dto.UserLikedIdsDTO;

import java.util.List;

@RestController
@RequestMapping("/liked")
public class UserLikedController {

    @Autowired
    private UserLikedService likedService;

    @GetMapping("/all")
    public List<UserLikedIdsDTO> getAllLiked() {
        return likedService.getAllLikedIds();
    }


    // Add new liked relation using form-data
    @PostMapping(value = "/save", consumes = "multipart/form-data")
    public UserLiked saveLiked(
        @RequestParam("user_id") Integer userId,
        @RequestParam("music_id") Integer musicId
    ) {
        UserLiked liked = new UserLiked();

        User user = new User();
        user.setUserId(userId);
        liked.setUser(user);

        MusicInfo music = new MusicInfo();
        music.setMusicId(musicId);
        liked.setMusic(music);

        return likedService.addLiked(liked);
    }

    // Remove liked by likedId
    @DeleteMapping("/remove/{id}")
    public ResponseEntity<?> removeLiked(@PathVariable Integer id) {
        if (id == null || id <= 0) {
            return ResponseEntity.badRequest().body("Invalid like ID");
        }
        
        try {
            likedService.removeLiked(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(e.getMessage());
        }
    }
}
