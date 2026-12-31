package com.jxust.grade.mapper;

import com.jxust.grade.entity.Clazz;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClazzMapper {

    List<Clazz> selectAll(@Param("kw") String kw, @Param("majorId") Long majorId);

    Clazz findById(@Param("id") Long id);

    int insert(Clazz clazz);

    int update(Clazz clazz);

    int deleteById(@Param("id") Long id);

    long countStudents(@Param("classId") Long classId);
}
