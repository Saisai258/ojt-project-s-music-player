package com.OJTProject.API.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.OJTProject.API.Service.UserFavoriteService;
import com.OJTProject.API.dto.UserFavoriteIdsDTO;
import com.OJTProject.API.entity.MusicInfo;
import com.OJTProject.API.entity.User;
import com.OJTProject.API.entity.UserFavorite;

@RestController
@RequestMapping("/favorites")
public class UserFavoriteController {

    @Autowired
    private UserFavoriteService favService;

    // ✅ Get all favorites (userId + musicId)
    @GetMapping("/all")
    public List<UserFavoriteIdsDTO> getAllFavorites() {
        return favService.getAllFavoriteIds();
    }

    // ✅ Add Favorite
    @PostMapping(value = "/add", consumes = "multipart/form-data")
    public UserFavorite addFavorite(
        @RequestParam("user_id") Integer userId,
        @RequestParam("music_id") Integer musicId
    ) {
        UserFavorite favorite = new UserFavorite();

        User user = new User();
        user.setUserId(userId);
        favorite.setUser(user);

        MusicInfo music = new MusicInfo();
        music.setMusicId(musicId);
        favorite.setMusic(music);

        return favService.addFavorite(favorite);
    }

    // ✅ Remove Favorite
    @DeleteMapping("/remove/{id}")
    public ResponseEntity<?> removeFavorite(@PathVariable Integer id) {
        if (id == null || id <= 0) {
            return ResponseEntity.badRequest().body("Invalid favorite ID");
        }
        
        try {
        	favService.removeFavorite(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(e.getMessage());
        }
    }
}
