package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findByOrderId(String orderId);

}