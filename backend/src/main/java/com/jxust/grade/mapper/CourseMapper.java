package com.jxust.grade.mapper;

import com.jxust.grade.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseMapper {

    List<Course> selectPage(@Param("kw") String kw, @Param("courseType") String courseType,
                            @Param("offset") int offset, @Param("size") int size);

    long countPage(@Param("kw") String kw, @Param("courseType") String courseType);

    List<Course> selectAll();

    Course findById(@Param("id") Long id);

    int insert(Course course);

    int update(Course course);

    int deleteById(@Param("id") Long id);

    long countOfferings(@Param("courseId") Long courseId);
}
