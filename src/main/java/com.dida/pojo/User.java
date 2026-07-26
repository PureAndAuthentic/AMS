package com.dida.pojo;

import java.util.Date;
import java.util.List;

public class User {
    private Integer id;
    private String userName;
    private String password;
    private Integer roleId;      // 角色ID
    private String roleName;     // 角色名称
    private Date createTime;

    public User() {}

    public User(Integer id, String userName, String password, Integer roleId, String roleName, List<String> permissions, Date createTime) {
        this.id = id;
        this.userName = userName;
        this.password = password;
        this.roleId = roleId;
        this.roleName = roleName;
        this.createTime = createTime;
    }

    // Getter & Setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Integer getRoleId() { return roleId; }
    public void setRoleId(Integer roleId) { this.roleId = roleId; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", userName='" + userName + '\'' +
                ", password='" + password + '\'' +
                ", roleId=" + roleId +
                ", roleName='" + roleName + '\'' +
                ", createTime=" + createTime +
                '}';
    }
}