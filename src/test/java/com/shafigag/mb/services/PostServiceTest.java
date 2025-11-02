package com.shafigag.mb.services;

import com.shafigag.mb.data.dto.CreatePostRequest;
import com.shafigag.mb.data.dto.PostResponse;
import com.shafigag.mb.data.entities.Post;
import com.shafigag.mb.data.entities.Role;
import com.shafigag.mb.data.entities.User;
import com.shafigag.mb.data.repos.PostRepository;
import com.shafigag.mb.data.repos.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private PostService postService;

    private Post post;
    private User user;
    private CreatePostRequest createPostRequest;
    private PostResponse postResponse;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUserName("testuser");
        user.setRole(Role.USER);

        post = new Post();
        post.setId(1L);
        post.setTitle("Test Post");
        post.setContent("Test Content");
        post.setUser(user);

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
    void testCreatePost_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(modelMapper.map(createPostRequest, Post.class)).thenReturn(post);
        when(postRepository.save(any(Post.class))).thenReturn(post);
        when(modelMapper.map(post, PostResponse.class)).thenReturn(postResponse);

        PostResponse result = postService.createPost(createPostRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Post", result.getTitle());
        verify(userRepository).findById(1L);
        verify(postRepository).save(post);
        assertEquals(user, post.getUser());
    }

    @Test
    void testCreatePost_UserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            postService.createPost(createPostRequest);
        });

        assertEquals("User not found with id: 1", exception.getMessage());
        verify(userRepository).findById(1L);
        verify(postRepository, never()).save(any());
    }

    @Test
    void testGetPostById_Success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(modelMapper.map(post, PostResponse.class)).thenReturn(postResponse);

        PostResponse result = postService.getPostById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Post", result.getTitle());
        verify(postRepository).findById(1L);
    }

    @Test
    void testGetPostById_NotFound() {
        when(postRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            postService.getPostById(1L);
        });

        assertEquals("Post not found with id: 1", exception.getMessage());
        verify(postRepository).findById(1L);
        verify(modelMapper, never()).map(any(), eq(PostResponse.class));
    }

    @Test
    void testGetAllPosts_Success() {
        Post post2 = new Post();
        post2.setId(2L);
        post2.setTitle("Post 2");
        post2.setContent("Content 2");

        PostResponse postResponse2 = new PostResponse();
        postResponse2.setId(2L);
        postResponse2.setTitle("Post 2");

        List<Post> posts = Arrays.asList(post, post2);
        when(postRepository.findAll()).thenReturn(posts);
        when(modelMapper.map(post, PostResponse.class)).thenReturn(postResponse);
        when(modelMapper.map(post2, PostResponse.class)).thenReturn(postResponse2);

        List<PostResponse> result = postService.getAllPosts();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(postRepository).findAll();
    }

    @Test
    void testUpdatePost_Success() {
        CreatePostRequest updateRequest = new CreatePostRequest();
        updateRequest.setTitle("Updated Post");
        updateRequest.setContent("Updated Content");

        Post updatedPost = new Post();
        updatedPost.setId(1L);
        updatedPost.setTitle("Updated Post");
        updatedPost.setContent("Updated Content");

        PostResponse updatedResponse = new PostResponse();
        updatedResponse.setId(1L);
        updatedResponse.setTitle("Updated Post");

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(postRepository.save(post)).thenReturn(updatedPost);
        when(modelMapper.map(updatedPost, PostResponse.class)).thenReturn(updatedResponse);

        PostResponse result = postService.updatePost(1L, updateRequest);

        assertNotNull(result);
        assertEquals("Updated Post", result.getTitle());
        verify(postRepository).findById(1L);
        verify(postRepository).save(post);
    }

    @Test
    void testUpdatePost_NotFound() {
        CreatePostRequest updateRequest = new CreatePostRequest();
        when(postRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            postService.updatePost(1L, updateRequest);
        });

        assertEquals("Post not found with id: 1", exception.getMessage());
        verify(postRepository).findById(1L);
        verify(postRepository, never()).save(any());
    }

    @Test
    void testUpdatePost_WithUserChange() {
        User newUser = new User();
        newUser.setId(2L);
        newUser.setUserName("newuser");

        CreatePostRequest updateRequest = new CreatePostRequest();
        updateRequest.setTitle("Updated Post");
        updateRequest.setUserId(2L);

        Post updatedPost = new Post();
        updatedPost.setId(1L);
        updatedPost.setTitle("Updated Post");
        updatedPost.setUser(newUser);

        PostResponse updatedResponse = new PostResponse();
        updatedResponse.setId(1L);
        updatedResponse.setTitle("Updated Post");

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(userRepository.findById(2L)).thenReturn(Optional.of(newUser));
        when(postRepository.save(post)).thenReturn(updatedPost);
        when(modelMapper.map(updatedPost, PostResponse.class)).thenReturn(updatedResponse);

        PostResponse result = postService.updatePost(1L, updateRequest);

        assertNotNull(result);
        assertEquals("Updated Post", result.getTitle());
        verify(userRepository).findById(2L);
        verify(postRepository).save(post);
        assertEquals(newUser, post.getUser());
    }

    @Test
    void testUpdatePost_UserNotFound() {
        CreatePostRequest updateRequest = new CreatePostRequest();
        updateRequest.setUserId(999L);

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            postService.updatePost(1L, updateRequest);
        });

        assertEquals("User not found with id: 999", exception.getMessage());
        verify(userRepository).findById(999L);
        verify(postRepository, never()).save(any());
    }

    @Test
    void testDeletePost_Success() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        doNothing().when(postRepository).delete(post);

        postService.deletePost(1L);

        verify(postRepository).findById(1L);
        verify(postRepository).delete(post);
    }

    @Test
    void testDeletePost_NotFound() {
        when(postRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            postService.deletePost(1L);
        });

        assertEquals("Post not found with id: 1", exception.getMessage());
        verify(postRepository).findById(1L);
        verify(postRepository, never()).delete(any());
    }
}

