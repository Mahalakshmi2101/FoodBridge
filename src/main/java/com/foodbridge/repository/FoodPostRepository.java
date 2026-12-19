package com.foodbridge.repository;

import com.foodbridge.model.FoodPost;
import com.foodbridge.model.PostStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FoodPostRepository extends JpaRepository<FoodPost, Long> {

    List<FoodPost> findByStatusAndPickupWindowEndBefore(PostStatus status, LocalDateTime time);
}
