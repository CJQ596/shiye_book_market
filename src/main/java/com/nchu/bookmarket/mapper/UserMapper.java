package com.nchu.bookmarket.mapper;

import com.nchu.bookmarket.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {
    User findByUsername(@Param("username") String username);

    User findById(@Param("id") Long id);

    int insert(User user);

    List<User> listAll();

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /** 仅允许更新 role='USER' 的记录，管理员账号在 SQL 层也被保护。 */
    int updateStatusForUser(@Param("id") Long id, @Param("status") Integer status);
}
