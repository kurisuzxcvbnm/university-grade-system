package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.Student;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {
    String BASE_SELECT = """
            SELECT s.*, c.name AS class_name, c.code AS class_code, m.name AS major_name,
                   d.name AS department_name, u.username AS username
            FROM student s
            LEFT JOIN class_info c ON c.id = s.class_id
            LEFT JOIN major m ON m.id = s.major_id
            LEFT JOIN department d ON d.id = s.department_id
            LEFT JOIN sys_user u ON u.id = s.user_id
            """;

    @Select("""
            <script>
            """ + BASE_SELECT + """
            <where>
              <if test="classId != null"> AND s.class_id = #{classId} </if>
              <if test="majorId != null"> AND s.major_id = #{majorId} </if>
              <if test="departmentId != null"> AND s.department_id = #{departmentId} </if>
              <if test="status != null and status != ''"> AND s.status = #{status} </if>
              <if test="keyword != null and keyword != ''">
                AND (s.name LIKE CONCAT('%', #{keyword}, '%') OR s.student_no LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            ORDER BY s.student_no LIMIT #{offset}, #{limit}
            </script>
            """)
    List<Map<String, Object>> search(@Param("classId") Long classId, @Param("majorId") Long majorId,
                                     @Param("departmentId") Long departmentId, @Param("status") String status,
                                     @Param("keyword") String keyword, @Param("offset") int offset,
                                     @Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(*) FROM student s
            <where>
              <if test="classId != null"> AND s.class_id = #{classId} </if>
              <if test="majorId != null"> AND s.major_id = #{majorId} </if>
              <if test="departmentId != null"> AND s.department_id = #{departmentId} </if>
              <if test="status != null and status != ''"> AND s.status = #{status} </if>
              <if test="keyword != null and keyword != ''">
                AND (s.name LIKE CONCAT('%', #{keyword}, '%') OR s.student_no LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            </script>
            """)
    long countSearch(@Param("classId") Long classId, @Param("majorId") Long majorId,
                     @Param("departmentId") Long departmentId, @Param("status") String status,
                     @Param("keyword") String keyword);

    @Select(BASE_SELECT + " WHERE s.id = #{id}")
    Map<String, Object> findDetailById(Long id);

    @Select("SELECT * FROM student WHERE id = #{id}")
    Student findById(Long id);

    @Select("SELECT * FROM student WHERE user_id = #{userId}")
    Student findByUserId(Long userId);

    @Select("SELECT * FROM student WHERE student_no = #{studentNo}")
    Student findByStudentNo(String studentNo);

    @Select("SELECT * FROM student ORDER BY id")
    List<Student> listAll();

    @Insert("""
            INSERT INTO student(student_no, name, gender, birthday, class_id, major_id, department_id,
                                enrollment_year, phone, email, status, user_id)
            VALUES(#{studentNo}, #{name}, #{gender}, #{birthday}, #{classId}, #{majorId}, #{departmentId},
                   #{enrollmentYear}, #{phone}, #{email}, #{status}, #{userId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Student s);

    @Update("""
            UPDATE student SET student_no=#{studentNo}, name=#{name}, gender=#{gender}, birthday=#{birthday},
                   class_id=#{classId}, major_id=#{majorId}, department_id=#{departmentId},
                   enrollment_year=#{enrollmentYear}, phone=#{phone}, email=#{email}, status=#{status}
            WHERE id=#{id}
            """)
    int update(Student s);

    @Delete("DELETE FROM student WHERE id = #{id}")
    int deleteById(Long id);
}
