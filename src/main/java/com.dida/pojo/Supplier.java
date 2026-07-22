package com.dida.pojo;

import java.util.Date;

public class Supplier {
    private Integer id;
    private String name;
    private String contact;
    private String phone;
    private String address;
    private Integer status;
    private Date createTime;

    public Supplier() {}

    // getter / setter 省略（请自行生成，或直接使用Lombok）
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}