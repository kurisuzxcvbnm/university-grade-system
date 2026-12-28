package com.example.gradesystem.mapper;

import com.example.gradesystem.entity.AuditLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AuditLogMapper {
    @Select("SELECT * FROM audit_log ORDER BY id DESC LIMIT #{limit}")
    List<AuditLog> listRecent(@Param("limit") int limit);

    @Insert("""
            INSERT INTO audit_log(operator_id, operator_name, action, target, detail, create_time)
            VALUES(#{operatorId}, #{operatorName}, #{action}, #{target}, #{detail}, #{createTime})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AuditLog log);
}
