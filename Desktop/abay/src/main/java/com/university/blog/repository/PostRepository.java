package com.university.blog.repository;

import com.university.blog.domain.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findAllByStatus(Post.Status status, Pageable pageable);

    Page<Post> findAllByAuthorId(Long authorId, Pageable pageable);
}
