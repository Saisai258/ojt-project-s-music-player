package com.OJTProject.API.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserLikedIdsDTO {

    @JsonProperty("userId")
    private Integer userId;

    @JsonProperty("musicId")
    private Integer musicId;

    // Default constructor for JSON deserialization
    public UserLikedIdsDTO() {
    }

    public UserLikedIdsDTO(Integer userId, Integer musicId) {
        this.userId = userId;
        this.musicId = musicId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getMusicId() {
        return musicId;
    }

    public void setMusicId(Integer musicId) {
        this.musicId = musicId;
    }

    @Override
    public String toString() { 
        return "UserLikedIdsDTO{" +
                "userId=" + userId +
                ", musicId=" + musicId +
                '}';
    }
}
