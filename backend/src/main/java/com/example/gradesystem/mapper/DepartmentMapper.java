package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.Department;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DepartmentMapper {
    @Select("SELECT * FROM department ORDER BY id")
    List<Department> listAll();

    @Select("SELECT * FROM department WHERE id = #{id}")
    Department findById(Long id);

    @Insert("INSERT INTO department(code, name, dean, office, create_time) VALUES(#{code}, #{name}, #{dean}, #{office}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Department d);

    @Update("UPDATE department SET code=#{code}, name=#{name}, dean=#{dean}, office=#{office} WHERE id=#{id}")
    int update(Department d);

    @Delete("DELETE FROM department WHERE id = #{id}")
    int deleteById(Long id);
}
