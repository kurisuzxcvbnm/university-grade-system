package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.Grade;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface GradeMapper {
    String BASE_SELECT = """
            SELECT g.*, s.student_no, s.name AS student_name, s.gender,
                   c.code AS class_code, c.name AS class_name, m.name AS major_name, d.name AS department_name,
                   co.code AS course_code, co.name AS course_name, co.credits, co.course_type,
                   tc.code AS teaching_class_code, t.name AS teacher_name, t.id AS teacher_id,
                   sem.name AS semester_name, sem.code AS semester_code
            FROM grade g
            JOIN student s ON s.id = g.student_id
            LEFT JOIN class_info c ON c.id = s.class_id
            LEFT JOIN major m ON m.id = s.major_id
            LEFT JOIN department d ON d.id = s.department_id
            JOIN course co ON co.id = g.course_id
            JOIN teaching_class tc ON tc.id = g.teaching_class_id
            LEFT JOIN teacher t ON t.id = tc.teacher_id
            LEFT JOIN semester sem ON sem.id = g.semester_id
            """;

    String SEARCH_WHERE = """
            <where>
              <if test="semesterId != null"> AND g.semester_id = #{semesterId} </if>
              <if test="courseId != null"> AND g.course_id = #{courseId} </if>
              <if test="teachingClassId != null"> AND g.teaching_class_id = #{teachingClassId} </if>
              <if test="classId != null"> AND s.class_id = #{classId} </if>
              <if test="majorId != null"> AND s.major_id = #{majorId} </if>
              <if test="departmentId != null"> AND s.department_id = #{departmentId} </if>
              <if test="studentId != null"> AND g.student_id = #{studentId} </if>
              <if test="teacherId != null"> AND tc.teacher_id = #{teacherId} </if>
              <if test="status != null and status != ''"> AND g.status = #{status} </if>
              <if test="passStatus != null and passStatus != ''"> AND g.pass_status = #{passStatus} </if>
              <if test="minScore != null"> AND g.total_score &gt;= #{minScore} </if>
              <if test="maxScore != null"> AND g.total_score &lt;= #{maxScore} </if>
              <if test="keyword != null and keyword != ''">
                AND (s.name LIKE CONCAT('%', #{keyword}, '%') OR s.student_no LIKE CONCAT('%', #{keyword}, '%')
                     OR co.name LIKE CONCAT('%', #{keyword}, '%') OR tc.code LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            """;

    @Select("""
            <script>
            """ + BASE_SELECT + """
            """ + SEARCH_WHERE + """
            ORDER BY sem.code DESC, g.id DESC LIMIT #{offset}, #{limit}
            </script>
            """)
    List<Map<String, Object>> search(@Param("semesterId") Long semesterId, @Param("courseId") Long courseId,
                                     @Param("teachingClassId") Long teachingClassId, @Param("classId") Long classId,
                                     @Param("majorId") Long majorId, @Param("departmentId") Long departmentId,
                                     @Param("studentId") Long studentId, @Param("teacherId") Long teacherId,
                                     @Param("status") String status, @Param("passStatus") String passStatus,
                                     @Param("minScore") Double minScore, @Param("maxScore") Double maxScore,
                                     @Param("keyword") String keyword, @Param("offset") int offset,
                                     @Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(*) FROM grade g
            JOIN student s ON s.id = g.student_id
            JOIN course co ON co.id = g.course_id
            JOIN teaching_class tc ON tc.id = g.teaching_class_id
            """ + SEARCH_WHERE + """
            </script>
            """)
    long countSearch(@Param("semesterId") Long semesterId, @Param("courseId") Long courseId,
                     @Param("teachingClassId") Long teachingClassId, @Param("classId") Long classId,
                     @Param("majorId") Long majorId, @Param("departmentId") Long departmentId,
                     @Param("studentId") Long studentId, @Param("teacherId") Long teacherId,
                     @Param("status") String status, @Param("passStatus") String passStatus,
                     @Param("minScore") Double minScore, @Param("maxScore") Double maxScore,
                     @Param("keyword") String keyword);

    @Select(BASE_SELECT + " WHERE g.id = #{id}")
    Map<String, Object> findDetailById(Long id);

    @Select("SELECT * FROM grade WHERE id = #{id}")
    Grade findById(Long id);

    @Select("SELECT * FROM grade WHERE teaching_class_id = #{teachingClassId} AND student_id = #{studentId} LIMIT 1")
    Grade findByClassAndStudent(@Param("teachingClassId") Long teachingClassId, @Param("studentId") Long studentId);

    @Insert("""
            INSERT INTO grade(enrollment_id, teaching_class_id, student_id, course_id, semester_id,
                              regular_score, midterm_score, final_score, lab_score, total_score,
                              grade_point, credit_point, letter_grade, pass_status, status, recorded_by, recorded_at, remark)
            VALUES(#{enrollmentId}, #{teachingClassId}, #{studentId}, #{courseId}, #{semesterId},
                   #{regularScore}, #{midtermScore}, #{finalScore}, #{labScore}, #{totalScore},
                   #{gradePoint}, #{creditPoint}, #{letterGrade}, #{passStatus}, #{status}, #{recordedBy}, #{recordedAt}, #{remark})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Grade g);

    @Update("""
            UPDATE grade SET regular_score=#{regularScore}, midterm_score=#{midtermScore},
                   final_score=#{finalScore}, lab_score=#{labScore}, total_score=#{totalScore},
                   grade_point=#{gradePoint}, credit_point=#{creditPoint}, letter_grade=#{letterGrade},
                   pass_status=#{passStatus}, status=#{status}, recorded_by=#{recordedBy},
                   recorded_at=#{recordedAt}, remark=#{remark}
            WHERE id=#{id}
            """)
    int update(Grade g);

    @Delete("DELETE FROM grade WHERE id = #{id}")
    int deleteById(Long id);

    @Select("""
            SELECT status, COUNT(*) AS cnt FROM grade GROUP BY status
            """)
    List<Map<String, Object>> countByStatus();

    @Select("""
            SELECT COUNT(*) AS total, AVG(total_score) AS avg_score, MAX(total_score) AS max_score,
                   MIN(total_score) AS min_score, SUM(CASE WHEN total_score < 60 THEN 1 ELSE 0 END) AS fail_count,
                   SUM(credit_point) AS total_credit_point
            FROM grade
            """)
    Map<String, Object> overallSummary();

    @Select("""
            SELECT CASE
                     WHEN total_score >= 90 THEN '90-100'
                     WHEN total_score >= 80 THEN '80-89'
                     WHEN total_score >= 70 THEN '70-79'
                     WHEN total_score >= 60 THEN '60-69'
                     ELSE '0-59' END AS bucket,
                   COUNT(*) AS cnt
            FROM grade GROUP BY bucket ORDER BY bucket DESC
            """)
    List<Map<String, Object>> scoreDistribution();

    @Select("""
            SELECT sem.id AS semester_id, sem.name AS semester_name, COUNT(*) AS cnt,
                   ROUND(AVG(g.total_score), 2) AS avg_score,
                   ROUND(SUM(CASE WHEN g.total_score >= 60 THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS pass_rate
            FROM grade g JOIN semester sem ON sem.id = g.semester_id
            GROUP BY sem.id, sem.name, sem.code ORDER BY sem.code
            """)
    List<Map<String, Object>> statisticsBySemester();

    @Select("""
            SELECT c.id AS class_id, c.name AS class_name, d.name AS department_name,
                   COUNT(*) AS cnt, ROUND(AVG(g.total_score), 2) AS avg_score,
                   ROUND(SUM(CASE WHEN g.total_score < 60 THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS fail_rate
            FROM grade g JOIN student s ON s.id = g.student_id
            JOIN class_info c ON c.id = s.class_id
            LEFT JOIN major m ON m.id = c.major_id
            LEFT JOIN department d ON d.id = m.department_id
            GROUP BY c.id, c.name, d.name ORDER BY avg_score DESC
            """)
    List<Map<String, Object>> statisticsByClass();

    @Select("""
            SELECT co.id AS course_id, co.name AS course_name, co.credits, COUNT(*) AS cnt,
                   ROUND(AVG(g.total_score), 2) AS avg_score, MAX(g.total_score) AS max_score,
                   MIN(g.total_score) AS min_score,
                   ROUND(SUM(CASE WHEN g.total_score < 60 THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS fail_rate
            FROM grade g JOIN course co ON co.id = g.course_id
            GROUP BY co.id, co.name, co.credits ORDER BY avg_score ASC
            """)
    List<Map<String, Object>> statisticsByCourse();

    @Select("""
            SELECT s.id AS student_id, s.student_no, s.name AS student_name, c.name AS class_name,
                   ROUND(SUM(g.credit_point) / SUM(co.credits), 2) AS gpa,
                   ROUND(AVG(g.total_score), 2) AS avg_score, COUNT(*) AS course_count
            FROM grade g JOIN student s ON s.id = g.student_id
            JOIN course co ON co.id = g.course_id
            LEFT JOIN class_info c ON c.id = s.class_id
            WHERE g.status = '已复核'
            GROUP BY s.id, s.student_no, s.name, c.name
            ORDER BY gpa DESC LIMIT #{limit}
            """)
    List<Map<String, Object>> topStudents(@Param("limit") int limit);

    @Select("""
            SELECT sem.name AS semester_name, COUNT(*) AS course_count,
                   ROUND(SUM(g.credit_point) / SUM(co.credits), 2) AS gpa,
                   ROUND(AVG(g.total_score), 2) AS avg_score, SUM(co.credits) AS earned_credits
            FROM grade g JOIN course co ON co.id = g.course_id
            JOIN semester sem ON sem.id = g.semester_id
            WHERE g.student_id = #{studentId} AND g.status = '已复核'
            GROUP BY sem.id, sem.name, sem.code ORDER BY sem.code
            """)
    List<Map<String, Object>> studentSemesterSummary(Long studentId);

    @Select("""
            SELECT s.id AS student_id, s.name AS student_name, s.student_no, c.name AS class_name,
                   ROUND(SUM(g.credit_point) / SUM(co.credits), 2) AS gpa
            FROM grade g JOIN student s ON s.id = g.student_id
            JOIN course co ON co.id = g.course_id
            LEFT JOIN class_info c ON c.id = s.class_id
            WHERE s.class_id = #{classId} AND g.status = '已复核'
            GROUP BY s.id, s.name, s.student_no, c.name
            ORDER BY gpa DESC
            """)
    List<Map<String, Object>> classRanking(Long classId);
}
