package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.Teacher;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface TeacherMapper {
    @Select("""
            SELECT t.*, d.name AS department_name, u.username AS username
            FROM teacher t LEFT JOIN department d ON d.id = t.department_id
            LEFT JOIN sys_user u ON u.id = t.user_id ORDER BY t.teacher_no
            """)
    List<Map<String, Object>> listAll();

    @Select("SELECT * FROM teacher WHERE id = #{id}")
    Teacher findById(Long id);

    @Select("SELECT * FROM teacher WHERE user_id = #{userId}")
    Teacher findByUserId(Long userId);

    @Select("SELECT * FROM teacher WHERE teacher_no = #{teacherNo}")
    Teacher findByTeacherNo(String teacherNo);

    @Insert("""
            INSERT INTO teacher(teacher_no, name, gender, title, department_id, phone, email, user_id)
            VALUES(#{teacherNo}, #{name}, #{gender}, #{title}, #{departmentId}, #{phone}, #{email}, #{userId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Teacher t);

    @Update("""
            UPDATE teacher SET teacher_no=#{teacherNo}, name=#{name}, gender=#{gender}, title=#{title},
                   department_id=#{departmentId}, phone=#{phone}, email=#{email} WHERE id=#{id}
            """)
    int update(Teacher t);

    @Delete("DELETE FROM teacher WHERE id = #{id}")
    int deleteById(Long id);
}
