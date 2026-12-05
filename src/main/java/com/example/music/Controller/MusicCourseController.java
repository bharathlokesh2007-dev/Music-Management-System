package com.example.music.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.music.Model.MusicCourseEntity;
import com.example.music.Service.MusicCourseService;

import jakarta.validation.Valid;

/**
 * REST controller exposing CRUD and search endpoints for music academy courses.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MusicCourseController {

    private final MusicCourseService service;

    public MusicCourseController(MusicCourseService service) {
        this.service = service;
    }

    @PostMapping("/music-courses")
    public ResponseEntity<MusicCourseEntity> createCourse(@Valid @RequestBody MusicCourseEntity course) {
        MusicCourseEntity saved = service.createCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/music-courses")
    public List<MusicCourseEntity> getAllCourses() {
        return service.getAllCourses();
    }

    @GetMapping("/music-courses/{id}")
    public MusicCourseEntity getCourseById(@PathVariable Long id) {
        return service.getCourseById(id);
    }

    @PutMapping("/music-courses/{id}")
    public MusicCourseEntity updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody MusicCourseEntity course) {
        return service.updateCourse(id, course);
    }

    @DeleteMapping("/music-courses/{id}")
    public ResponseEntity<String> deleteCourse(@PathVariable Long id) {
        service.deleteCourse(id);
        return ResponseEntity.ok("Music course deleted successfully");
    }

    @GetMapping("/music-courses/instrument/{instrumentName}")
    public List<MusicCourseEntity> getCoursesByInstrument(@PathVariable String instrumentName) {
        return service.getCoursesByInstrument(instrumentName);
    }

    @GetMapping("/music-courses/level/{skillLevel}")
    public List<MusicCourseEntity> getCoursesBySkillLevel(@PathVariable String skillLevel) {
        return service.getCoursesBySkillLevel(skillLevel);
    }
}
