package com.dida.pojo;

import java.util.Date;

public class RequisitionRegistration {
    private Integer id;
    private String requisitionNo;
    private String recipient;
    private String phone;
    private Integer totalQuantity;
    private Date expectedReturnTime;
    private Date actualReturnTime;
    private Integer status; // 0使用中 1已归还
    private Date createTime;
    private Date updateTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getRequisitionNo() { return requisitionNo; }
    public void setRequisitionNo(String requisitionNo) { this.requisitionNo = requisitionNo; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getTotalQuantity() { return totalQuantity; }
    public void setTotalQuantity(Integer totalQuantity) { this.totalQuantity = totalQuantity; }
    public Date getExpectedReturnTime() { return expectedReturnTime; }
    public void setExpectedReturnTime(Date expectedReturnTime) { this.expectedReturnTime = expectedReturnTime; }
    public Date getActualReturnTime() { return actualReturnTime; }
    public void setActualReturnTime(Date actualReturnTime) { this.actualReturnTime = actualReturnTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}