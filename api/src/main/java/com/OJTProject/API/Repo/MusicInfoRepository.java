package com.OJTProject.API.Repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.OJTProject.API.entity.MusicInfo;

@Repository
public interface MusicInfoRepository extends JpaRepository<MusicInfo, Integer> {
}
