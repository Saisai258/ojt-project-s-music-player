package com.OJTProject.API.dto;

public class UserFavoriteIdsDTO {
    private Integer userId;
    private Integer musicId;

    public UserFavoriteIdsDTO(Integer userId, Integer musicId) {
        this.userId = userId;
        this.musicId = musicId;
    }

    public Integer getUserId() {
        return userId;
    }

    public Integer getMusicId() {
        return musicId;
    }
}
