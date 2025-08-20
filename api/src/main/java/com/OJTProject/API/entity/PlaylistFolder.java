package com.OJTProject.API.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Playlist_Folder")
public class PlaylistFolder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "folder_id")
    private int folderId;

    private String folderName;
    
    // Relationship back to User
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
 // PlaylistFolder.java
    @OneToMany(mappedBy = "folder")
    @JsonIgnore		
    private List<UserPlaylist> playlists;
}