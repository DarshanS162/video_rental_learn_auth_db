package com.crio.rentalvdoauth.learnjwtauth;

import com.crio.rentalvdoauth.learnjwtauth.dto.VideoRequest;
import com.crio.rentalvdoauth.learnjwtauth.dto.VideoResponse;
import com.crio.rentalvdoauth.learnjwtauth.entity.Video;
import com.crio.rentalvdoauth.learnjwtauth.exception.ResourceNotFoundException;
import com.crio.rentalvdoauth.learnjwtauth.repository.VideoRepository;
import com.crio.rentalvdoauth.learnjwtauth.serviceImpl.VideoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class VideoServiceTests {
    
    @Mock
    private VideoRepository videoRepository;
    
    @InjectMocks
    private VideoServiceImpl videoService;
    
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    public void testCreateVideoSuccess() {
        VideoRequest request = new VideoRequest();
        request.setTitle("Test Movie");
        request.setDirector("Test Director");
        request.setGenre("Action");
        
        Video video = new Video();
        video.setId(1L);
        video.setTitle("Test Movie");
        video.setDirector("Test Director");
        video.setGenre("Action");
        video.setAvailable(true);
        
        when(videoRepository.save(any(Video.class))).thenReturn(video);
        
        VideoResponse response = videoService.createVideo(request);
        
        assertNotNull(response);
        assertEquals("Test Movie", response.getTitle());
        assertEquals(true, response.getAvailable());
        verify(videoRepository, times(1)).save(any(Video.class));
    }
    
    @Test
    public void testGetVideoByIdSuccess() {
        Video video = new Video();
        video.setId(1L);
        video.setTitle("Test Movie");
        video.setDirector("Test Director");
        video.setGenre("Action");
        video.setAvailable(true);
        
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        
        VideoResponse response = videoService.getVideoById(1L);
        
        assertNotNull(response);
        assertEquals("Test Movie", response.getTitle());
    }
    
    @Test
    public void testGetVideoByIdNotFound() {
        when(videoRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> videoService.getVideoById(1L));
    }
    
    @Test
    public void testGetAllVideos() {
        Video video1 = new Video();
        video1.setId(1L);
        video1.setTitle("Movie 1");
        video1.setAvailable(true);
        
        Video video2 = new Video();
        video2.setId(2L);
        video2.setTitle("Movie 2");
        video2.setAvailable(true);
        
        when(videoRepository.findAll()).thenReturn(Arrays.asList(video1, video2));
        
        List<VideoResponse> responses = videoService.getAllVideos();
        
        assertNotNull(responses);
        assertEquals(2, responses.size());
    }
    
    @Test
    public void testUpdateVideoSuccess() {
        Video video = new Video();
        video.setId(1L);
        video.setTitle("Old Title");
        video.setDirector("Old Director");
        video.setGenre("Action");
        
        VideoRequest request = new VideoRequest();
        request.setTitle("New Title");
        request.setDirector("New Director");
        request.setGenre("Comedy");
        
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        when(videoRepository.save(any(Video.class))).thenReturn(video);
        
        VideoResponse response = videoService.updateVideo(1L, request);
        
        assertNotNull(response);
        assertEquals("New Title", response.getTitle());
        assertEquals("New Director", response.getDirector());
    }
    
    @Test
    public void testDeleteVideoSuccess() {
        Video video = new Video();
        video.setId(1L);
        
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        
        videoService.deleteVideo(1L);
        
        verify(videoRepository, times(1)).delete(video);
    }
    
    @Test
    public void testDeleteVideoNotFound() {
        when(videoRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> videoService.deleteVideo(1L));
    }
}
