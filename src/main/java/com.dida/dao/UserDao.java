package com.dida.dao;

import com.dida.pojo.User;
import org.springframework.jdbc.core.RowMapper;

public class UserDao extends BaseDao<User> {

    private static final RowMapper<User> USER_ROW_MAPPER = (rs, rowNum) -> {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUserName(rs.getString("user_name"));
        u.setPassword(rs.getString("password"));
        u.setRoleId(rs.getInt("roleId"));
        u.setRoleName(rs.getString("roleName"));
        u.setCreateTime(rs.getTimestamp("create_time"));
        return u;
    };

    public User findByUserName(String userName) {
        String sql = "SELECT u.id, u.user_name, u.password, u.create_time, " +
                "r.id AS roleId, r.role_name AS roleName " +
                "FROM sys_user u " +
                "LEFT JOIN sys_user_role ur ON u.id = ur.user_id " +
                "LEFT JOIN sys_role r ON ur.role_id = r.id " +
                "WHERE u.user_name = ?";
        return super.queryForObject(sql, USER_ROW_MAPPER, userName);
    }
}