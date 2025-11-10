package com.sahanDev.course_content_backend.repository;

import com.sahanDev.course_content_backend.model.CourseContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseContentRepository extends JpaRepository<CourseContent, Long> {
}
