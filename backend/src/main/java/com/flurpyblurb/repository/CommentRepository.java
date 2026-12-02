package com.flurpyblurb.repository;

import com.flurpyblurb.model.Comment;
import com.flurpyblurb.model.NewsPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostOrderByCreatedAtAsc(NewsPost post);

    long countByPost(NewsPost post);

    @Modifying
    @Query("delete from Comment c where c.post = :post")
    void deleteByPost(@Param("post") NewsPost post);
}
