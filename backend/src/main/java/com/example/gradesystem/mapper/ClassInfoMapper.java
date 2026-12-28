package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.ClassInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ClassInfoMapper {
    @Select("""
            SELECT c.*, m.name AS major_name, d.name AS department_name, t.name AS head_teacher_name,
                   (SELECT COUNT(*) FROM student s WHERE s.class_id = c.id) AS student_count
            FROM class_info c
            LEFT JOIN major m ON m.id = c.major_id
            LEFT JOIN department d ON d.id = m.department_id
            LEFT JOIN teacher t ON t.id = c.head_teacher_id
            ORDER BY c.grade DESC, c.code
            """)
    List<Map<String, Object>> listAll();

    @Select("SELECT * FROM class_info WHERE id = #{id}")
    ClassInfo findById(Long id);

    @Insert("INSERT INTO class_info(code, name, major_id, grade, class_size, head_teacher_id, create_time) " +
            "VALUES(#{code}, #{name}, #{majorId}, #{grade}, #{classSize}, #{headTeacherId}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ClassInfo c);

    @Update("UPDATE class_info SET code=#{code}, name=#{name}, major_id=#{majorId}, grade=#{grade}, class_size=#{classSize}, head_teacher_id=#{headTeacherId} WHERE id=#{id}")
    int update(ClassInfo c);

    @Delete("DELETE FROM class_info WHERE id = #{id}")
    int deleteById(Long id);
}
