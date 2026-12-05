package com.example.music.DAO;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.example.music.Model.MusicCourseEntity;
import com.example.music.Repository.MusicCourseRepository;

/**
 * Data access object encapsulating persistence operations for music courses.
 */
@Component
public class MusicCourseDAO {

    private final MusicCourseRepository repository;

    public MusicCourseDAO(MusicCourseRepository repository) {
        this.repository = repository;
    }

    public MusicCourseEntity saveCourse(MusicCourseEntity course) {
        return repository.save(course);
    }

    public List<MusicCourseEntity> getAllCourses() {
        return repository.findAll();
    }

    public MusicCourseEntity getCourseById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Music course not found with ID: " + id));
    }

    public MusicCourseEntity updateCourse(Long id, MusicCourseEntity course) {
        MusicCourseEntity existing = getCourseById(id);
        existing.setCourseName(course.getCourseName());
        existing.setInstrumentName(course.getInstrumentName());
        existing.setInstructorName(course.getInstructorName());
        existing.setSkillLevel(course.getSkillLevel());
        existing.setDurationMonths(course.getDurationMonths());
        existing.setCourseFee(course.getCourseFee());
        existing.setCourseMode(course.getCourseMode());
        return repository.save(existing);
    }

    public void deleteCourse(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Music course not found with ID: " + id);
        }
        repository.deleteById(id);
    }

    public List<MusicCourseEntity> findByInstrumentName(String instrumentName) {
        return repository.findByInstrumentName(instrumentName);
    }

    public List<MusicCourseEntity> findBySkillLevel(String skillLevel) {
        return repository.findBySkillLevel(skillLevel);
    }
}
