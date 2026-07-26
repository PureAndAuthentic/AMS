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

    public boolean validateUserNamePassword(String userName, String password){
        if(userName == "^[a-zA-Z][a-zA-Z0-9_]{3,15}$" && password == "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*?&]{6,18}$"){
            return true;
        }else{
            return false;
        }
    }

    /**
     * 根据用户user_name查询其所有权限字符串（通过角色-权限关联）
     */
    public List<String> getUserPermissions(String userName) {
        return userDao.findPermissionsByUserName(userName);
    }
}