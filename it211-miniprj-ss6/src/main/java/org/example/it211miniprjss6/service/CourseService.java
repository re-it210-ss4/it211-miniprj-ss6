package org.example.it211miniprjss6.service;

import org.example.it211miniprjss6.dto.request.CourseRequestDTO;
import org.example.it211miniprjss6.entity.Course;
import org.example.it211miniprjss6.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public Page<Course> getAllCourses(Pageable pageable) {
        return courseRepository.findAll(pageable);
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học với ID: " + id));
    }

    public Course createCourse(CourseRequestDTO dto) {
        Course course = new Course();
        course.setName(dto.getName());
        course.setDescription(dto.getDescription());
        course.setPrice(dto.getPrice());
        return courseRepository.save(course);
    }

    public Course updateFullCourse(Long id, CourseRequestDTO dto) {
        Course course = getCourseById(id);
        course.setName(dto.getName());
        course.setDescription(dto.getDescription());
        course.setPrice(dto.getPrice());
        return courseRepository.save(course);
    }

    public Course updatePartialCourse(Long id, Map<String, Object> updates) {
        Course course = getCourseById(id);
        if (updates.containsKey("name")) course.setName((String) updates.get("name"));
        if (updates.containsKey("description")) course.setDescription((String) updates.get("description"));
        if (updates.containsKey("price")) {
            Object priceObj = updates.get("price");
            double price = (priceObj instanceof Integer) ? ((Integer) priceObj).doubleValue() : (Double) priceObj;
            course.setPrice(price);
        }
        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        Course course = getCourseById(id);
        if (course.getImageUrl() != null) {
            fileStorageService.deleteFile(course.getImageUrl());
        }
        courseRepository.deleteById(id);
    }

    public Course uploadImage(Long id, MultipartFile file) {
        Course course = getCourseById(id);
        // Xóa ảnh cũ nếu tồn tại
        if (course.getImageUrl() != null) {
            fileStorageService.deleteFile(course.getImageUrl());
        }
        // Lưu ảnh mới
        String fileName = fileStorageService.storeFile(file);
        course.setImageUrl(fileName);
        return courseRepository.save(course);
    }

    public Course deleteImage(Long id) {
        Course course = getCourseById(id);
        if (course.getImageUrl() != null) {
            fileStorageService.deleteFile(course.getImageUrl());
            course.setImageUrl(null);
            return courseRepository.save(course);
        }
        throw new RuntimeException("Khóa học không có ảnh để xóa");
    }
}