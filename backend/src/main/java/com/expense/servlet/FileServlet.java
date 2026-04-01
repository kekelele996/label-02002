package com.expense.servlet;

import com.expense.service.FileService;
import com.expense.util.NotFoundException;
import com.expense.util.ResponseUtil;
import com.expense.util.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件 Servlet
 * 处理凭证图片的上传和下载
 */
public class FileServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(FileServlet.class);
    private final FileService fileService = FileService.getInstance();

    /**
     * GET /api/files?name={filename} - 下载文件
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String filename = request.getParameter("name");
            
            if (filename == null || filename.trim().isEmpty()) {
                ResponseUtil.badRequest(response, "文件名不能为空");
                return;
            }

            File file = fileService.getFile(filename);
            String contentType = fileService.getContentType(filename);
            
            // 设置响应头
            response.setContentType(contentType);
            response.setContentLengthLong(file.length());
            response.setHeader("Content-Disposition", "inline; filename=\"" + filename + "\"");
            
            // 输出文件内容
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }
        } catch (NotFoundException e) {
            ResponseUtil.notFound(response, e.getMessage());
        } catch (ValidationException e) {
            ResponseUtil.badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("下载文件失败", e);
            ResponseUtil.serverError(response, "下载文件失败");
        }
    }

    /**
     * POST /api/files - 上传文件
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Part filePart = request.getPart("file");
            
            if (filePart == null) {
                ResponseUtil.badRequest(response, "请选择要上传的文件");
                return;
            }

            String filename = fileService.saveFile(filePart);
            
            Map<String, Object> data = new HashMap<>();
            data.put("filename", filename);
            ResponseUtil.success(response, "上传成功", data);
        } catch (ValidationException e) {
            ResponseUtil.badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("上传文件失败", e);
            ResponseUtil.serverError(response, "上传文件失败");
        }
    }
}
