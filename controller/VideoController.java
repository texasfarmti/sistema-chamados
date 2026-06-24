package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.model.Video;
import com.bitrx.sistemachamados.repository.VideoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.List;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class VideoController {
    @Autowired
    private VideoRepository repository;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadVideo(
            @RequestParam("file") MultipartFile file,
            @RequestParam("orderId") String orderId
    ) {
        try {
            String dateFolder = LocalDate.now().toString();

            String fileName = orderId + "_" + System.currentTimeMillis() + ".webm";

            Path path = Paths.get("C:/videos/" + dateFolder + "/" + fileName);

            Files.createDirectories(path.getParent());
            Files.write(path, file.getBytes());

            Video video = new Video();
            video.setOrderId(orderId);
            video.setFilePath("videos/" + dateFolder + "/" + fileName);
            video.setCreatedAt(LocalDateTime.now());

            repository.save(video);

            return ResponseEntity.ok("Vídeo salvo com sucesso!");
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao salvar: " + e.getMessage());
        }
    }

    @GetMapping("/videos/{orderId}")
    public List<Video> getVideos(@PathVariable String orderId) {
    return repository.findByOrderId(orderId);
    }
}