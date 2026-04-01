package com.expense.servlet;

import com.expense.entity.Record;
import com.expense.service.FileService;
import com.expense.service.RecordService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 导出 Servlet
 * 处理收支记录的导出（CSV 或 ZIP 包含凭证图片）
 */
public class ExportServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ExportServlet.class);
    private final RecordService recordService = RecordService.getInstance();
    private final FileService fileService = FileService.getInstance();

    /**
     * GET /api/export - 导出收支记录
     * 参数 includeVouchers=true 时导出 ZIP（含凭证图片），否则导出 CSV
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String type = request.getParameter("type");
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            boolean includeVouchers = "true".equals(request.getParameter("includeVouchers"));

            LocalDate startDate = parseDate(startDateStr);
            LocalDate endDate = parseDate(endDateStr);

            List<Record> records = recordService.queryRecords(type, startDate, endDate);

            if (includeVouchers) {
                exportAsZip(response, records);
            } else {
                exportAsCsv(response, records);
            }
        } catch (Exception e) {
            logger.error("导出记录失败", e);
            response.setStatus(500);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":500,\"message\":\"导出失败\"}");
        }
    }

    /**
     * 导出为 CSV
     */
    private void exportAsCsv(HttpServletResponse response, List<Record> records) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        String filename = "expense_records_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        PrintWriter writer = response.getWriter();
        writer.write('\ufeff'); // BOM
        writeCsvContent(writer, records);
        writer.flush();

        logger.info("导出 CSV 成功，共 {} 条", records.size());
    }

    /**
     * 导出为 ZIP（含凭证图片）
     */
    private void exportAsZip(HttpServletResponse response, List<Record> records) throws IOException {
        response.setContentType("application/zip");
        String filename = "expense_records_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".zip";
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        try (ZipOutputStream zos = new ZipOutputStream(response.getOutputStream())) {
            zos.setLevel(ZipOutputStream.DEFLATED);

            // 添加 CSV 文件
            zos.putNextEntry(new ZipEntry("records.csv"));
            OutputStreamWriter osw = new OutputStreamWriter(zos, "UTF-8");
            PrintWriter writer = new PrintWriter(osw);
            writer.write('\ufeff'); // BOM
            writeCsvContent(writer, records);
            writer.flush();
            zos.closeEntry();

            // 添加凭证图片到 vouchers 目录
            int voucherCount = 0;
            for (Record record : records) {
                String voucherFile = record.getVoucherFile();
                if (voucherFile != null && !voucherFile.isEmpty()) {
                    try {
                        File file = fileService.getFile(voucherFile);
                        if (file.exists()) {
                            zos.putNextEntry(new ZipEntry("vouchers/" + voucherFile));
                            try (FileInputStream fis = new FileInputStream(file)) {
                                byte[] buffer = new byte[4096];
                                int len;
                                while ((len = fis.read(buffer)) > 0) {
                                    zos.write(buffer, 0, len);
                                }
                            }
                            zos.closeEntry();
                            voucherCount++;
                        }
                    } catch (Exception e) {
                        logger.warn("无法添加凭证文件: {}", voucherFile, e);
                    }
                }
            }

            zos.finish();
            logger.info("导出 ZIP 成功，共 {} 条记录，{} 个凭证", records.size(), voucherCount);
        }
    }

    /**
     * 写入 CSV 内容
     */
    private void writeCsvContent(PrintWriter writer, List<Record> records) {
        writer.println("时间,类型,分类,金额,备注,凭证文件");

        for (Record record : records) {
            String time = record.getCreateTime() != null
                    ? record.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    : "";
            String typeStr = "income".equals(record.getType()) ? "收入" : "支出";
            String category = escapeCSV(record.getCategory());
            String amount = record.getAmount() != null ? record.getAmount().toString() : "0";
            String remark = escapeCSV(record.getRemark() != null ? record.getRemark() : "");
            String voucher = record.getVoucherFile() != null ? record.getVoucherFile() : "";

            writer.println(String.format("%s,%s,%s,%s,%s,%s",
                    time, typeStr, category, amount, remark, voucher));
        }
    }

    /**
     * 解析日期字符串
     */
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * CSV 字段转义
     */
    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
