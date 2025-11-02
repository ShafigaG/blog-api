package com.shafigag.mb.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shafigag.mb.data.dto.CreatePostRequest;
import com.shafigag.mb.data.dto.PostResponse;
import com.shafigag.mb.services.PostService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = PostController.class,
        excludeAutoConfiguration = {
                org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class
        },
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "com\\.shafigag\\.mb\\.(config|security)\\..*"
        )
)
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PostService postService;

    @Autowired
    private ObjectMapper objectMapper;

    private CreatePostRequest createPostRequest;
    private PostResponse postResponse;

    @BeforeEach
    void setUp() {
        createPostRequest = new CreatePostRequest();
        createPostRequest.setTitle("Test Post");
        createPostRequest.setContent("Test Content");
        createPostRequest.setUserId(1L);

        postResponse = new PostResponse();
        postResponse.setId(1L);
        postResponse.setTitle("Test Post");
        postResponse.setContent("Test Content");
    }

    @Test
    void testCreatePost_Success() throws Exception {
        when(postService.createPost(any(CreatePostRequest.class))).thenReturn(postResponse);

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createPostRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Test Post"))
                .andExpect(jsonPath("$.content").value("Test Content"));

        verify(postService).createPost(any(CreatePostRequest.class));
    }

    @Test
    void testCreatePost_ValidationError() throws Exception {
        CreatePostRequest invalidRequest = new CreatePostRequest();

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(postService, never()).createPost(any());
    }

    @Test
    void testGetPostById_Success() throws Exception {
        when(postService.getPostById(1L)).thenReturn(postResponse);

        mockMvc.perform(get("/api/posts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Test Post"));

        verify(postService).getPostById(1L);
    }

    @Test
    void testGetPostById_NotFound() throws Exception {
        when(postService.getPostById(1L))
                .thenThrow(new IllegalArgumentException("Post not found with id: 1"));

        mockMvc.perform(get("/api/posts/1"))
                .andExpect(status().isNotFound());

        verify(postService).getPostById(1L);
    }

    @Test
    void testGetAllPosts_Success() throws Exception {
        PostResponse postResponse2 = new PostResponse();
        postResponse2.setId(2L);
        postResponse2.setTitle("Post 2");

        List<PostResponse> posts = Arrays.asList(postResponse, postResponse2);
        when(postService.getAllPosts()).thenReturn(posts);

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L));

        verify(postService).getAllPosts();
    }

    @Test
    void testUpdatePost_Success() throws Exception {
        CreatePostRequest updateRequest = new CreatePostRequest();
        updateRequest.setTitle("Updated Post");
        updateRequest.setContent("Updated Content");
        updateRequest.setUserId(1L);

        PostResponse updatedResponse = new PostResponse();
        updatedResponse.setId(1L);
        updatedResponse.setTitle("Updated Post");

        when(postService.updatePost(eq(1L), any(CreatePostRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Post"));

        verify(postService).updatePost(eq(1L), any(CreatePostRequest.class));
    }

    @Test
    void testDeletePost_Success() throws Exception {
        doNothing().when(postService).deletePost(1L);

        mockMvc.perform(delete("/api/posts/1"))
                .andExpect(status().isNoContent());

        verify(postService).deletePost(1L);
    }
}

