package com.flurpyblurb.repository;

import com.flurpyblurb.model.NewsPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NewsPostRepository extends JpaRepository<NewsPost, Long> {

    Page<NewsPost> findAllByOrderByPublishedAtDesc(Pageable pageable);

    List<NewsPost> findTop3ByOrderByPublishedAtDesc();
}
