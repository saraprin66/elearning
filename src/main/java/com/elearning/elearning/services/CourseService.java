package com.elearning.elearning.services;

import com.elearning.elearning.entities.Course;
import com.elearning.elearning.entities.User;
import com.elearning.elearning.repositories.CourseRepository;
import com.elearning.elearning.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseService {
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Course createCourse(Course course, Long teacherId) {
        Optional<User> teacher = userRepository.findById(teacherId);
        if (teacher.isPresent() && "TEACHER".equals(teacher.get().getRole().getName())) {
            course.setTeacher(teacher.get());
            return courseRepository.save(course);
        }
        throw new RuntimeException("User is not a teacher or not found");
    }
    
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }
    
    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }
    
    public List<Course> getCoursesByTeacher(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId);
    }
    
    public Course updateCourse(Long id, Course courseDetails) {
        return courseRepository.findById(id).map(course -> {
            course.setTitle(courseDetails.getTitle());
            course.setDescription(courseDetails.getDescription());
            course.setCategory(courseDetails.getCategory());
            course.setDifficulty(courseDetails.getDifficulty());
            return courseRepository.save(course);
        }).orElseThrow(() -> new RuntimeException("Course not found"));
    }
    
    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }
}