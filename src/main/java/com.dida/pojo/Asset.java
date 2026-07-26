package com.dida.pojo;

import java.util.Date;
import java.util.Map;

public class Asset {
    private Integer id;
    private String code;
    private String name;
    private Integer categoryId;
    private Integer supplierId;
    private Integer currentQuantity;
    private Integer safetyQuantity;
    private Date purchaseDate;
    private Integer warrantyMonths;
    private Integer status;
    private Date createTime;
    private Map<String, Object> extra;   // 新增：动态扩展属性

    // 扩展字段（非数据库字段）
    private String categoryName;
    private String supplierName;

    // getter/setter 全部生成
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public Integer getSupplierId() { return supplierId; }
    public void setSupplierId(Integer supplierId) { this.supplierId = supplierId; }
    public Integer getCurrentQuantity() { return currentQuantity; }
    public void setCurrentQuantity(Integer currentQuantity) { this.currentQuantity = currentQuantity; }
    public Integer getSafetyQuantity() { return safetyQuantity; }
    public void setSafetyQuantity(Integer safetyQuantity) { this.safetyQuantity = safetyQuantity; }
    public Date getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(Date purchaseDate) { this.purchaseDate = purchaseDate; }
    public Integer getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(Integer warrantyMonths) { this.warrantyMonths = warrantyMonths; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public Map<String, Object> getExtra() { return extra; }
    public void setExtra(Map<String, Object> extra) { this.extra = extra; }
}