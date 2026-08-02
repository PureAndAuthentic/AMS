package com.dida.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Excel 导出工具类（支持日期格式化 + Map/JSON 类型处理）
 */
public class ExcelExportUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    /**
     * 导出 Excel（支持日期格式化和扩展字段 extra）
     */
    public static <T> void exportExcel(HttpServletResponse response, String fileName,
                                       List<T> dataList, Class<T> clazz,
                                       String[] fieldNames, String[] headers) throws Exception {
        if (fieldNames == null || fieldNames.length == 0) {
            throw new IllegalArgumentException("fieldNames 不能为空");
        }
        if (headers == null) {
            headers = fieldNames;
        }

        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100);
             OutputStream out = response.getOutputStream()) {

            Sheet sheet = workbook.createSheet("资产列表");

            // 创建日期格式样式
            CellStyle dateCellStyle = workbook.createCellStyle();
            CreationHelper createHelper = workbook.getCreationHelper();
            dateCellStyle.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-MM-dd"));

            // 创建表头
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256);
            }

            // 填充数据
            int rowNum = 1;
            for (T obj : dataList) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < fieldNames.length; i++) {
                    Object value = getFieldValue(obj, fieldNames[i]);
                    Cell cell = row.createCell(i);

                    if (value == null) {
                        cell.setCellValue("");
                    } else if (value instanceof Number) {
                        cell.setCellValue(((Number) value).doubleValue());
                    } else if (value instanceof Boolean) {
                        cell.setCellValue((Boolean) value);
                    } else if (value instanceof Date) {
                        cell.setCellValue((Date) value);
                        cell.setCellStyle(dateCellStyle);  // 关键：设置日期格式
                    } else if (value instanceof Map) {
                        // 处理 extra 字段：转为 JSON 字符串
                        try {
                            cell.setCellValue(objectMapper.writeValueAsString(value));
                        } catch (JsonProcessingException e) {
                            cell.setCellValue(value.toString());
                        }
                    } else {
                        cell.setCellValue(value.toString());
                    }
                }
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition",
                    "attachment; filename=" + URLEncoder.encode(fileName + ".xlsx", "UTF-8"));
            workbook.write(out);
            out.flush();
        } catch (IOException e) {
            throw new Exception("Excel 导出失败", e);
        }
    }

    /**
     * 通过反射获取字段值，支持嵌套对象和 Map
     */
    private static Object getFieldValue(Object obj, String fieldName) {
        try {
            // 尝试直接获取字段
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // 如果字段不存在，尝试使用 getter 方法
            String methodName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
            try {
                java.lang.reflect.Method method = obj.getClass().getMethod(methodName);
                return method.invoke(obj);
            } catch (Exception ex) {
                // 忽略，返回 null
                return null;
            }
        }
    }
}