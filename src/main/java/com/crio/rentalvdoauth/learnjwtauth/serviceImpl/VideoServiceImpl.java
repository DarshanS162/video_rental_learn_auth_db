package com.crio.rentalvdoauth.learnjwtauth.serviceImpl;

import com.crio.rentalvdoauth.learnjwtauth.dto.VideoRequest;
import com.crio.rentalvdoauth.learnjwtauth.dto.VideoResponse;
import com.crio.rentalvdoauth.learnjwtauth.entity.Video;
import com.crio.rentalvdoauth.learnjwtauth.exception.ResourceNotFoundException;
import com.crio.rentalvdoauth.learnjwtauth.repository.VideoRepository;
import com.crio.rentalvdoauth.learnjwtauth.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VideoServiceImpl implements VideoService {
    
    @Autowired
    private VideoRepository videoRepository;
    
    @Override
    public VideoResponse createVideo(VideoRequest videoRequest) {
        Video video = new Video();
        video.setTitle(videoRequest.getTitle());
        video.setDirector(videoRequest.getDirector());
        video.setGenre(videoRequest.getGenre());
        video.setAvailable(true);
        
        Video savedVideo = videoRepository.save(video);
        return convertToResponse(savedVideo);
    }
    
    @Override
    public VideoResponse getVideoById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        return convertToResponse(video);
    }
    
    @Override
    public List<VideoResponse> getAllVideos() {
        return videoRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public VideoResponse updateVideo(Long id, VideoRequest videoRequest) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        
        video.setTitle(videoRequest.getTitle());
        video.setDirector(videoRequest.getDirector());
        video.setGenre(videoRequest.getGenre());
        
        Video updatedVideo = videoRepository.save(video);
        return convertToResponse(updatedVideo);
    }
    
    @Override
    public void deleteVideo(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        videoRepository.delete(video);
    }
    
    @Override
    public Video getVideoByIdEntity(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
    }
    
    private VideoResponse convertToResponse(Video video) {
        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDirector(),
                video.getGenre(),
                video.getAvailable()
        );
    }
}
