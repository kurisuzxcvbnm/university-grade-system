package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.Enrollment;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface EnrollmentMapper {
    @Select("""
            <script>
            SELECT e.*, s.student_no, s.name AS student_name, c.name AS class_name,
                   tc.code AS teaching_class_code, co.name AS course_name, co.credits,
                   t.name AS teacher_name, sem.name AS semester_name
            FROM enrollment e
            JOIN student s ON s.id = e.student_id
            LEFT JOIN class_info c ON c.id = s.class_id
            JOIN teaching_class tc ON tc.id = e.teaching_class_id
            JOIN course co ON co.id = tc.course_id
            LEFT JOIN teacher t ON t.id = tc.teacher_id
            LEFT JOIN semester sem ON sem.id = e.semester_id
            <where>
              <if test="teachingClassId != null"> AND e.teaching_class_id = #{teachingClassId} </if>
              <if test="studentId != null"> AND e.student_id = #{studentId} </if>
              <if test="semesterId != null"> AND e.semester_id = #{semesterId} </if>
              <if test="status != null and status != ''"> AND e.status = #{status} </if>
              <if test="keyword != null and keyword != ''">
                AND (s.name LIKE CONCAT('%', #{keyword}, '%') OR s.student_no LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            ORDER BY e.id LIMIT #{offset}, #{limit}
            </script>
            """)
    List<Map<String, Object>> search(@Param("teachingClassId") Long teachingClassId, @Param("studentId") Long studentId,
                                     @Param("semesterId") Long semesterId, @Param("status") String status,
                                     @Param("keyword") String keyword, @Param("offset") int offset,
                                     @Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(*) FROM enrollment e JOIN student s ON s.id = e.student_id
            <where>
              <if test="teachingClassId != null"> AND e.teaching_class_id = #{teachingClassId} </if>
              <if test="studentId != null"> AND e.student_id = #{studentId} </if>
              <if test="semesterId != null"> AND e.semester_id = #{semesterId} </if>
              <if test="status != null and status != ''"> AND e.status = #{status} </if>
              <if test="keyword != null and keyword != ''">
                AND (s.name LIKE CONCAT('%', #{keyword}, '%') OR s.student_no LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            </script>
            """)
    long countSearch(@Param("teachingClassId") Long teachingClassId, @Param("studentId") Long studentId,
                     @Param("semesterId") Long semesterId, @Param("status") String status,
                     @Param("keyword") String keyword);

    @Select("SELECT * FROM enrollment WHERE teaching_class_id = #{teachingClassId} AND student_id = #{studentId} AND status = '正常'")
    Enrollment findActive(@Param("teachingClassId") Long teachingClassId, @Param("studentId") Long studentId);

    @Select("SELECT * FROM enrollment WHERE id = #{id}")
    Enrollment findById(Long id);

    @Insert("""
            INSERT INTO enrollment(teaching_class_id, student_id, semester_id, enroll_time, status)
            VALUES(#{teachingClassId}, #{studentId}, #{semesterId}, NOW(), #{status})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Enrollment e);

    @Delete("DELETE FROM enrollment WHERE id = #{id}")
    int deleteById(Long id);
}
