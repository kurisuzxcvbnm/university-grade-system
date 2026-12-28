package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.Course;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface CourseMapper {
    @Select("""
            SELECT c.*, d.name AS department_name, t.name AS teacher_name
            FROM course c LEFT JOIN department d ON d.id = c.department_id
            LEFT JOIN teacher t ON t.id = c.teacher_id ORDER BY c.code
            """)
    List<Map<String, Object>> listAll();

    @Select("SELECT * FROM course WHERE id = #{id}")
    Course findById(Long id);

    @Insert("""
            INSERT INTO course(code, name, credits, hours, theory_hours, lab_hours, course_type,
                               department_id, teacher_id, description)
            VALUES(#{code}, #{name}, #{credits}, #{hours}, #{theoryHours}, #{labHours}, #{courseType},
                   #{departmentId}, #{teacherId}, #{description})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Course c);

    @Update("""
            UPDATE course SET code=#{code}, name=#{name}, credits=#{credits}, hours=#{hours},
                   theory_hours=#{theoryHours}, lab_hours=#{labHours}, course_type=#{courseType},
                   department_id=#{departmentId}, teacher_id=#{teacherId}, description=#{description}
            WHERE id=#{id}
            """)
    int update(Course c);

    @Delete("DELETE FROM course WHERE id = #{id}")
    int deleteById(Long id);
}
