package com.shafigag.mb.data.repos;

import com.shafigag.mb.data.entities.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}
