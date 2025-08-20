package com.OJTProject.API.Repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.OJTProject.API.entity.UserFavorite;

@Repository
public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Integer> {
	@Modifying
    @Query("DELETE FROM UserPlaylist up WHERE up.user.userId = :userId")
    void deleteByUserId(@Param("userId") int userId);
}
