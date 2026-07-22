package com.dida.pojo;

import java.math.BigDecimal;
import java.util.Date;

public class MaintenanceOrderDetails {
    private Integer id;
    private Integer maintenanceOrderId;
    private Integer assetId;
    private String repairContent;
    private Integer quantity;
    private String unit;
    private BigDecimal repairDuration;
    private BigDecimal cost;
    private Date createTime;

    // 扩展字段
    private String assetCode;
    private String assetName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getMaintenanceOrderId() { return maintenanceOrderId; }
    public void setMaintenanceOrderId(Integer maintenanceOrderId) { this.maintenanceOrderId = maintenanceOrderId; }
    public Integer getAssetId() { return assetId; }
    public void setAssetId(Integer assetId) { this.assetId = assetId; }
    public String getRepairContent() { return repairContent; }
    public void setRepairContent(String repairContent) { this.repairContent = repairContent; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getRepairDuration() { return repairDuration; }
    public void setRepairDuration(BigDecimal repairDuration) { this.repairDuration = repairDuration; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getAssetCode() { return assetCode; }
    public void setAssetCode(String assetCode) { this.assetCode = assetCode; }
    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }
}