package com.dida.utils;

import com.dida.pojo.Asset;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Excel 导入工具类（支持 .xlsx 和 .xls）
 */
public class ExcelImportUtil {

    /**
     * 解析 Excel 输入流，转换为 Asset 列表
     * 列顺序：编码, 名称, 分类名称, 供应商名称, 当前库存, 安全库存, 购入日期, 质保月数, 状态
     * 状态映射：1-在库, 2-已领用, 3-维修中, 4-已报废
     */
    public static List<Asset> parseAssets(InputStream inputStream, List<String> errorMessages) throws Exception {
        List<Asset> assetList = new ArrayList<>();
        Workbook workbook = null;
        try {
            // 自动判断 Excel 版本
            workbook = WorkbookFactory.create(inputStream);
        } catch (Exception e) {
            errorMessages.add("无法读取 Excel 文件，请确认文件格式正确");
            return assetList;
        }

        Sheet sheet = workbook.getSheetAt(0);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        int rowIndex = 0;
        for (Row row : sheet) {
            if (rowIndex == 0) {
                rowIndex++;
                continue; // 跳过标题行
            }
            // 检查是否为空行（仅判断第一列是否为空）
            Cell firstCell = row.getCell(0);
            if (firstCell == null || firstCell.getCellType() == CellType.BLANK) {
                rowIndex++;
                continue;
            }

            try {
                Asset asset = new Asset();

                // 1. 编码（字符串）
                String code = getCellStringValue(row.getCell(0));
                if (code == null || code.trim().isEmpty()) {
                    errorMessages.add("第 " + rowIndex + " 行：资产编码不能为空");
                    rowIndex++;
                    continue;
                }
                asset.setCode(code.trim());

                // 2. 名称
                String name = getCellStringValue(row.getCell(1));
                if (name == null || name.trim().isEmpty()) {
                    errorMessages.add("第 " + rowIndex + " 行：资产名称不能为空");
                    rowIndex++;
                    continue;
                }
                asset.setName(name.trim());

                // 3. 分类名称（暂存，后续转为ID）
                String categoryName = getCellStringValue(row.getCell(2));
                if (categoryName == null || categoryName.trim().isEmpty()) {
                    errorMessages.add("第 " + rowIndex + " 行：分类名称不能为空");
                    rowIndex++;
                    continue;
                }
                asset.setCategoryName(categoryName.trim());

                // 4. 供应商名称（暂存）
                String supplierName = getCellStringValue(row.getCell(3));
                if (supplierName != null && !supplierName.trim().isEmpty()) {
                    asset.setSupplierName(supplierName.trim());
                }

                // 5. 当前库存
                Integer currentQty = getCellIntegerValue(row.getCell(4));
                asset.setCurrentQuantity(currentQty != null ? currentQty : 0);

                // 6. 安全库存
                Integer safetyQty = getCellIntegerValue(row.getCell(5));
                asset.setSafetyQuantity(safetyQty != null ? safetyQty : 5);

                // 7. 购入日期
                Date purchaseDate = getCellDateValue(row.getCell(6), dateFormat);
                asset.setPurchaseDate(purchaseDate);

                // 8. 质保月数
                Integer warranty = getCellIntegerValue(row.getCell(7));
                asset.setWarrantyMonths(warranty != null ? warranty : 12);

                // 9. 状态（数字）
                Integer status = getCellIntegerValue(row.getCell(8));
                if (status == null) {
                    asset.setStatus(1); // 默认在库
                } else {
                    asset.setStatus(status);
                }

                assetList.add(asset);

            } catch (Exception e) {
                errorMessages.add("第 " + rowIndex + " 行解析失败：" + e.getMessage());
            }
            rowIndex++;
        }
        workbook.close();
        return assetList;
    }

    // ---------- 辅助取值方法 ----------
    private static String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                // 如果是数字，转为字符串（避免科学计数法）
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return null;
        }
    }

    private static Integer getCellIntegerValue(Cell cell) {
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return (int) cell.getNumericCellValue();
            } else if (cell.getCellType() == CellType.STRING) {
                return Integer.parseInt(cell.getStringCellValue().trim());
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }

    private static Date getCellDateValue(Cell cell, SimpleDateFormat sdf) {
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return cell.getDateCellValue();
            } else if (cell.getCellType() == CellType.STRING) {
                return sdf.parse(cell.getStringCellValue().trim());
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }
}