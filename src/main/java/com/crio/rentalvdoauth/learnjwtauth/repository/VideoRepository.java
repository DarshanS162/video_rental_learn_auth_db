package com.crio.rentalvdoauth.learnjwtauth.repository;

import com.crio.rentalvdoauth.learnjwtauth.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
}
