package com.OJTProject.API.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "User_Liked")
public class UserLiked {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer likedId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "music_id", nullable = false)
    private MusicInfo music;
}
