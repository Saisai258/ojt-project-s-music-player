package com.OJTProject.API.entity;

import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Music_Info")
public class MusicInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "music_id")
    private int musicId;
    
    private String title;
    private String artist;
    private String album;
    
    @Lob
    private byte[] image;
    
    @Lob
    private byte[] audioData;
    
    // Relationship with UserPlaylist (if needed)
    @OneToMany(mappedBy = "music", cascade = CascadeType.ALL)
    private List<UserPlaylist> playlists;
}