package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.MembershipRequest;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MembershipRequestMapper {

    @Insert("""
            INSERT INTO membership_requests (user_id, status, paid_at)
            VALUES (#{userId}, #{status}, CURRENT_TIMESTAMP)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(MembershipRequest request);

    @Select("""
            SELECT mr.id, mr.user_id, u.username, u.real_name, u.phone, mr.status,
                   mr.paid_at, mr.approved_by, mr.approved_at, mr.created_at
            FROM membership_requests mr
            JOIN user_accounts u ON u.id = mr.user_id
            WHERE mr.user_id = #{userId}
            ORDER BY mr.created_at DESC
            LIMIT 1
            """)
    MembershipRequest findLatestByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT mr.id, mr.user_id, u.username, u.real_name, u.phone, mr.status,
                   mr.paid_at, mr.approved_by, mr.approved_at, mr.created_at
            FROM membership_requests mr
            JOIN user_accounts u ON u.id = mr.user_id
            WHERE mr.status = 'PENDING'
            ORDER BY mr.paid_at ASC
            """)
    List<MembershipRequest> findPending();

    @Select("SELECT COUNT(*) FROM membership_requests WHERE status = 'PENDING'")
    int countPending();

    @Select("""
            SELECT mr.id, mr.user_id, u.username, u.real_name, u.phone, mr.status,
                   mr.paid_at, mr.approved_by, mr.approved_at, mr.created_at
            FROM membership_requests mr
            JOIN user_accounts u ON u.id = mr.user_id
            WHERE mr.id = #{id}
            """)
    MembershipRequest findById(@Param("id") Long id);

    @Update("""
            UPDATE membership_requests
            SET status = 'APPROVED', approved_by = #{approvedBy}, approved_at = CURRENT_TIMESTAMP
            WHERE id = #{id} AND status = 'PENDING'
            """)
    int approve(@Param("id") Long id, @Param("approvedBy") Long approvedBy);
}
