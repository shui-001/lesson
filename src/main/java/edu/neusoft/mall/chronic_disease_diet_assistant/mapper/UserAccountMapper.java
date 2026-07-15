package edu.neusoft.mall.chronic_disease_diet_assistant.mapper;

import edu.neusoft.mall.chronic_disease_diet_assistant.model.UserAccount;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserAccountMapper {

    @Insert("""
            INSERT INTO user_accounts (username, password_hash, real_name, phone, role, is_member)
            VALUES (#{username}, #{passwordHash}, #{realName}, #{phone}, #{role}, #{member})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(UserAccount user);

    @Select("""
            SELECT id, username, password_hash, real_name, phone, role, is_member AS member, created_at
            FROM user_accounts
            WHERE username = #{username}
            """)
    UserAccount findByUsername(@Param("username") String username);

    @Select("""
            SELECT id, username, password_hash, real_name, phone, role, is_member AS member, created_at
            FROM user_accounts
            WHERE id = #{id}
            """)
    UserAccount findById(@Param("id") Long id);

    @Select("""
            SELECT id, username, password_hash, real_name, phone, role, is_member AS member, created_at
            FROM user_accounts
            ORDER BY created_at DESC
            """)
    List<UserAccount> findAll();

    @Select("SELECT COUNT(*) FROM user_accounts")
    int countAll();

    @Update("""
            UPDATE user_accounts
            SET real_name = #{realName}, phone = #{phone}
            WHERE id = #{id}
            """)
    void updateProfile(UserAccount user);

    @Update("""
            UPDATE user_accounts
            SET password_hash = #{passwordHash}
            WHERE id = #{id}
            """)
    void updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

    @Update("""
            UPDATE user_accounts
            SET role = #{role}
            WHERE id = #{id}
            """)
    void updateRole(@Param("id") Long id, @Param("role") String role);

    @Update("""
            UPDATE user_accounts
            SET is_member = #{member}
            WHERE id = #{id}
            """)
    void updateMember(@Param("id") Long id, @Param("member") boolean member);
}
