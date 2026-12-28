package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.Major;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface MajorMapper {
    @Select("""
            SELECT m.*, d.name AS department_name FROM major m
            LEFT JOIN department d ON d.id = m.department_id ORDER BY m.id
            """)
    List<Map<String, Object>> listAll();

    @Select("SELECT * FROM major WHERE id = #{id}")
    Major findById(Long id);

    @Insert("INSERT INTO major(code, name, department_id, degree, duration_years) " +
            "VALUES(#{code}, #{name}, #{departmentId}, #{degree}, #{durationYears})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Major m);

    @Update("UPDATE major SET code=#{code}, name=#{name}, department_id=#{departmentId}, degree=#{degree}, duration_years=#{durationYears} WHERE id=#{id}")
    int update(Major m);

    @Delete("DELETE FROM major WHERE id = #{id}")
    int deleteById(Long id);
}
