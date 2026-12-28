package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.GradeAppeal;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface GradeAppealMapper {
    @Select("""
            <script>
            SELECT a.*, s.student_no, s.name AS student_name, c.name AS class_name,
                   co.name AS course_name, g.total_score, g.status AS grade_status,
                   h.real_name AS handler_name
            FROM grade_appeal a
            JOIN student s ON s.id = a.student_id
            LEFT JOIN class_info c ON c.id = s.class_id
            JOIN grade g ON g.id = a.grade_id
            JOIN course co ON co.id = g.course_id
            LEFT JOIN sys_user h ON h.id = a.handler_id
            <where>
              <if test="status != null and status != ''"> AND a.status = #{status} </if>
              <if test="studentId != null"> AND a.student_id = #{studentId} </if>
              <if test="handlerId != null"> AND g.recorded_by = #{handlerId} </if>
            </where>
            ORDER BY a.id DESC
            </script>
            """)
    List<Map<String, Object>> search(@Param("status") String status, @Param("studentId") Long studentId,
                                     @Param("handlerId") Long handlerId);

    @Select("SELECT * FROM grade_appeal WHERE id = #{id}")
    GradeAppeal findById(Long id);

    @Select("SELECT COUNT(*) FROM grade_appeal WHERE status = '待处理'")
    long countPending();

    @Insert("""
            INSERT INTO grade_appeal(grade_id, student_id, reason, status, create_time)
            VALUES(#{gradeId}, #{studentId}, #{reason}, #{status}, #{createTime})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(GradeAppeal a);

    @Update("""
            UPDATE grade_appeal SET status=#{status}, handler_id=#{handlerId},
                   handle_remark=#{handleRemark}, handle_time=#{handleTime} WHERE id=#{id}
            """)
    int update(GradeAppeal a);
}
