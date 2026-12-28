package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface SysUserMapper {
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser findByUsername(String username);

    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    SysUser findById(Long id);

    @Select("SELECT id, username, real_name, role, phone, email, status, create_time FROM sys_user ORDER BY id")
    List<Map<String, Object>> listAll();

    @Select("""
            <script>
            SELECT id, username, real_name, role, phone, email, status, create_time FROM sys_user
            <where>
              <if test="role != null and role != ''"> AND role = #{role} </if>
              <if test="keyword != null and keyword != ''">
                AND (username LIKE CONCAT('%', #{keyword}, '%') OR real_name LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            ORDER BY id LIMIT #{offset}, #{limit}
            </script>
            """)
    List<Map<String, Object>> search(@Param("role") String role, @Param("keyword") String keyword,
                                     @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            SELECT COUNT(*) FROM sys_user
            <where>
              <if test="role != null and role != ''"> AND role = #{role} </if>
              <if test="keyword != null and keyword != ''">
                AND (username LIKE CONCAT('%', #{keyword}, '%') OR real_name LIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            </script>
            """)
    long countSearch(@Param("role") String role, @Param("keyword") String keyword);

    @Insert("INSERT INTO sys_user(username, password, real_name, role, phone, email, status, create_time) " +
            "VALUES(#{username}, #{password}, #{realName}, #{role}, #{phone}, #{email}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);

    @Update("UPDATE sys_user SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Update("UPDATE sys_user SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("UPDATE sys_user SET real_name=#{realName}, role=#{role}, phone=#{phone}, email=#{email} WHERE id=#{id}")
    int updateProfile(SysUser user);

    @Delete("DELETE FROM sys_user WHERE id = #{id}")
    int deleteById(Long id);
}
