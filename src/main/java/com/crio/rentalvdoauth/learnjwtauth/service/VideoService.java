package com.crio.rentalvdoauth.learnjwtauth.service;

import com.crio.rentalvdoauth.learnjwtauth.dto.VideoRequest;
import com.crio.rentalvdoauth.learnjwtauth.dto.VideoResponse;
import com.crio.rentalvdoauth.learnjwtauth.entity.Video;

import java.util.List;

public interface VideoService {
    VideoResponse createVideo(VideoRequest videoRequest);
    VideoResponse getVideoById(Long id);
    List<VideoResponse> getAllVideos();
    VideoResponse updateVideo(Long id, VideoRequest videoRequest);
    void deleteVideo(Long id);
    Video getVideoByIdEntity(Long id);
}
