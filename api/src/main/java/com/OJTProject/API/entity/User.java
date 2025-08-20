package com.OJTProject.API.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Getter
@Setter
@Entity
@Table(name = "User")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private int userId;

    private String name;
    private String email;
    private String password;

    @Lob
    private byte[] photo;
    
    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private List<UserPlaylist> userPlaylists;
    
    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private List<UserLiked> likedSongs;
    
    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private List<UserFavorite> favoriteSongs;

	public String getRole() {
		// TODO Auto-generated method stub
		return "user";
	}

}