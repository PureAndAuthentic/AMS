package com.dida.pojo;

import java.util.Date;

public class RequisitionRegistrationDetails {
    private Integer id;
    private Integer requisitionRegistrationId;
    private Integer assetId;
    private Integer quantity;
    private String unit;
    private Date createTime;

    // 扩展字段
    private String assetCode;
    private String assetName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getRequisitionRegistrationId() { return requisitionRegistrationId; }
    public void setRequisitionRegistrationId(Integer requisitionRegistrationId) { this.requisitionRegistrationId = requisitionRegistrationId; }
    public Integer getAssetId() { return assetId; }
    public void setAssetId(Integer assetId) { this.assetId = assetId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getAssetCode() { return assetCode; }
    public void setAssetCode(String assetCode) { this.assetCode = assetCode; }
    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }
}