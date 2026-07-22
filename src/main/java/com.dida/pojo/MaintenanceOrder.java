package com.dida.pojo;

import java.math.BigDecimal;
import java.util.Date;

public class MaintenanceOrder {
    private Integer id;
    private String maintenanceOrderNo;
    private String repairTechnician;
    private String phone;
    private BigDecimal repairDuration;
    private BigDecimal totalAmount;
    private Integer status; // 1待维修 2维修中 3已完成
    private String remark;
    private Date createTime;
    private Date updateTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getMaintenanceOrderNo() { return maintenanceOrderNo; }
    public void setMaintenanceOrderNo(String maintenanceOrderNo) { this.maintenanceOrderNo = maintenanceOrderNo; }
    public String getRepairTechnician() { return repairTechnician; }
    public void setRepairTechnician(String repairTechnician) { this.repairTechnician = repairTechnician; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public BigDecimal getRepairDuration() { return repairDuration; }
    public void setRepairDuration(BigDecimal repairDuration) { this.repairDuration = repairDuration; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}