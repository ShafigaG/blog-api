package com.shafigag.mb.services;

import com.shafigag.mb.data.dto.CreatePostRequest;
import com.shafigag.mb.data.dto.PostResponse;
import com.shafigag.mb.data.entities.Post;
import com.shafigag.mb.data.entities.User;
import com.shafigag.mb.data.repos.PostRepository;
import com.shafigag.mb.data.repos.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public PostService(PostRepository postRepository, UserRepository userRepository, ModelMapper modelMapper) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    public PostResponse createPost(CreatePostRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + request.getUserId()));

        Post post = modelMapper.map(request, Post.class);
        post.setUser(user);

        Post saved = postRepository.save(post);
        return modelMapper.map(saved, PostResponse.class);
    }

    public PostResponse getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found with id: " + id));
        return modelMapper.map(post, PostResponse.class);
    }

    public List<PostResponse> getAllPosts() {
        return postRepository.findAll()
                .stream()
                .map(post -> modelMapper.map(post, PostResponse.class))
                .toList();
    }

    public PostResponse updatePost(Long id, CreatePostRequest request) {
        Post existing = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found with id: " + id));

        if (request.getTitle() != null) existing.setTitle(request.getTitle());
        if (request.getContent() != null) existing.setContent(request.getContent());

        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + request.getUserId()));
            existing.setUser(user);
        }

        Post updated = postRepository.save(existing);
        return modelMapper.map(updated, PostResponse.class);
    }

    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found with id: " + id));
        postRepository.delete(post);
    }
}
