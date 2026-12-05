package com.example.music.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.music.Model.MusicCourseEntity;

/**
 * Spring Data JPA repository for music courses.
 */
public interface MusicCourseRepository extends JpaRepository<MusicCourseEntity, Long> {

    @Query("select m from MusicCourseEntity m where lower(m.instrumentName) like lower(concat('%', :instrumentName, '%'))")
    List<MusicCourseEntity> findByInstrumentName(@Param("instrumentName") String instrumentName);

    @Query("select m from MusicCourseEntity m where lower(m.skillLevel) = lower(:skillLevel)")
    List<MusicCourseEntity> findBySkillLevel(@Param("skillLevel") String skillLevel);
}
