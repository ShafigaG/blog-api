package com.shafigag.mb.data.dto;

import java.util.List;

public class UserResponseWithPosts {
    private Long id;

    private String userName;

    private List<PostResponse> postResponseList;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public List<PostResponse> getPostResponseList() {
        return postResponseList;
    }

    public void setPostResponseList(List<PostResponse> postResponseList) {
        this.postResponseList = postResponseList;
    }
}
