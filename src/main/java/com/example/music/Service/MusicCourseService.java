package com.example.music.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.music.DAO.MusicCourseDAO;
import com.example.music.Model.MusicCourseEntity;

/**
 * Business service layer for music academy course management.
 */
@Service
public class MusicCourseService {

    private final MusicCourseDAO dao;

    public MusicCourseService(MusicCourseDAO dao) {
        this.dao = dao;
    }

    public MusicCourseEntity createCourse(MusicCourseEntity course) {
        return dao.saveCourse(course);
    }

    public List<MusicCourseEntity> getAllCourses() {
        return dao.getAllCourses();
    }

    public MusicCourseEntity getCourseById(Long id) {
        return dao.getCourseById(id);
    }

    public MusicCourseEntity updateCourse(Long id, MusicCourseEntity course) {
        return dao.updateCourse(id, course);
    }

    public void deleteCourse(Long id) {
        dao.deleteCourse(id);
    }

    public List<MusicCourseEntity> getCoursesByInstrument(String instrumentName) {
        return dao.findByInstrumentName(instrumentName);
    }

    public List<MusicCourseEntity> getCoursesBySkillLevel(String skillLevel) {
        return dao.findBySkillLevel(skillLevel);
    }
}
