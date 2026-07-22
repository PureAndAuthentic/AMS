package com.dida.service;

import com.dida.dao.UserDao;
import com.dida.pojo.User;
import com.dida.pojo.PageBean;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class UserService extends BaseService<User> {

    private UserDao userDao = new UserDao();
    private JdbcTemplate jdbcTemplate = new JdbcTemplate(); // 需注入数据源，此处简化

    @Override
    public User findById(Integer id) {
        throw new UnsupportedOperationException("findById not implemented");
    }

    @Override
    public void save(User entity) {
        throw new UnsupportedOperationException("save not implemented");
    }

    @Override
    public void deleteById(Integer id) {
        throw new UnsupportedOperationException("deleteById not implemented");
    }

    @Override
    public PageBean<User> findByPage(int page, int pageSize, String keyword) {
        throw new UnsupportedOperationException("findByPage not implemented");
    }

    public User findByUserName(String userName) {
        return userDao.findByUserName(userName);
    }

    /**
     * 根据用户ID查询其所有权限字符串（通过角色-权限关联）
     */
    public List<String> getUserPermissions(int userId) {
        String sql = "SELECT p.permission_str FROM sys_user_role ur " +
                "JOIN sys_role_permission rp ON ur.role_id = rp.role_id " +
                "JOIN sys_permission p ON rp.permission_id = p.id " +
                "WHERE ur.user_id = ?";
        return jdbcTemplate.queryForList(sql, String.class, userId);
    }
}