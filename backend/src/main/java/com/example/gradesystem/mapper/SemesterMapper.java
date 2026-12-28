package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.Semester;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SemesterMapper {
    @Select("SELECT * FROM semester ORDER BY code DESC")
    List<Semester> listAll();

    @Select("SELECT * FROM semester WHERE is_current = 1 LIMIT 1")
    Semester findCurrent();

    @Select("SELECT * FROM semester WHERE id = #{id}")
    Semester findById(Long id);

    @Insert("INSERT INTO semester(code, name, start_date, end_date, is_current) VALUES(#{code}, #{name}, #{startDate}, #{endDate}, #{isCurrent})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Semester s);

    @Update("UPDATE semester SET code=#{code}, name=#{name}, start_date=#{startDate}, end_date=#{endDate}, is_current=#{isCurrent} WHERE id=#{id}")
    int update(Semester s);

    @Delete("DELETE FROM semester WHERE id = #{id}")
    int deleteById(Long id);
}
