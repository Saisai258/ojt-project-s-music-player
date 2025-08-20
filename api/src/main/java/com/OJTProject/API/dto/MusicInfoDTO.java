package com.OJTProject.API.dto;

import lombok.Data;

@Data
public class MusicInfoDTO {
    private Integer musicId;
    private String title;
    private String artist;
    private String album;
    private String image; // base64 string
    private String audio; // base64 string
}
