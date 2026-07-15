package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.OperationLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OperationLogMapper {

    @Insert("""
            INSERT INTO operation_logs
            (operator_id, operator_username, operator_role, action, target_type, target_id, detail)
            VALUES
            (#{operatorId}, #{operatorUsername}, #{operatorRole}, #{action}, #{targetType}, #{targetId}, #{detail})
            """)
    void insert(OperationLog log);

    @Select("""
            SELECT id, operator_id, operator_username, operator_role, action, target_type, target_id, detail, created_at
            FROM operation_logs
            ORDER BY created_at DESC, id DESC
            LIMIT #{limit}
            """)
    List<OperationLog> findRecent(@Param("limit") int limit);

    @Select("""
            SELECT id, operator_id, operator_username, operator_role, action, target_type, target_id, detail, created_at
            FROM operation_logs
            WHERE operator_id = #{operatorId}
            ORDER BY created_at DESC, id DESC
            """)
    List<OperationLog> findByOperatorId(@Param("operatorId") Long operatorId);
}
