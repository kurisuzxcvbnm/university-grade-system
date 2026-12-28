package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.TeachingClass;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface TeachingClassMapper {
    String BASE_SELECT = """
            SELECT tc.*, co.code AS course_code, co.name AS course_name, co.credits, co.course_type,
                   t.name AS teacher_name, t.teacher_no, sem.name AS semester_name, sem.code AS semester_code,
                   d.name AS department_name,
                   (SELECT COUNT(*) FROM enrollment e WHERE e.teaching_class_id = tc.id AND e.status = '正常') AS enrolled_count
            FROM teaching_class tc
            JOIN course co ON co.id = tc.course_id
            LEFT JOIN teacher t ON t.id = tc.teacher_id
            LEFT JOIN semester sem ON sem.id = tc.semester_id
            LEFT JOIN department d ON d.id = co.department_id
            """;

    @Select("""
            <script>
            """ + BASE_SELECT + """
            <where>
              <if test="semesterId != null"> AND tc.semester_id = #{semesterId} </if>
              <if test="teacherId != null"> AND tc.teacher_id = #{teacherId} </if>
              <if test="courseId != null"> AND tc.course_id = #{courseId} </if>
              <if test="keyword != null and keyword != ''">
                AND (co.name LIKE CONCAT('%', #{keyword}, '%') OR tc.code LIKE CONCAT('%', #{keyword}, '%')
                     OR t.name LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            ORDER BY tc.id
            </script>
            """)
    List<Map<String, Object>> search(@Param("semesterId") Long semesterId, @Param("teacherId") Long teacherId,
                                     @Param("courseId") Long courseId, @Param("keyword") String keyword);

    @Select(BASE_SELECT + " WHERE tc.id = #{id}")
    Map<String, Object> findDetailById(Long id);

    @Select("SELECT * FROM teaching_class WHERE id = #{id}")
    TeachingClass findById(Long id);

    @Insert("""
            INSERT INTO teaching_class(code, course_id, teacher_id, semester_id, class_time, location,
                                       capacity, week_range, target_class_ids)
            VALUES(#{code}, #{courseId}, #{teacherId}, #{semesterId}, #{classTime}, #{location},
                   #{capacity}, #{weekRange}, #{targetClassIds})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TeachingClass tc);

    @Update("""
            UPDATE teaching_class SET code=#{code}, course_id=#{courseId}, teacher_id=#{teacherId},
                   semester_id=#{semesterId}, class_time=#{classTime}, location=#{location},
                   capacity=#{capacity}, week_range=#{weekRange}, target_class_ids=#{targetClassIds}
            WHERE id=#{id}
            """)
    int update(TeachingClass tc);

    @Delete("DELETE FROM teaching_class WHERE id = #{id}")
    int deleteById(Long id);
}
