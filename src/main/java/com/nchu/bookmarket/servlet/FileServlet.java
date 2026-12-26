package com.nchu.bookmarket.servlet;

import com.nchu.bookmarket.service.FileStorageService;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;

/**
 * 上传图片访问 Servlet：只允许白名单文件名，读取 WAR 之外的 upload.dir，阻止目录穿越。
 */
public class FileServlet extends HttpServlet {
    private Path uploadRoot;

    @Override
    public void init() throws ServletException {
        try {
            WebApplicationContext context = WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
            FileStorageService storage = context.getBean(FileStorageService.class);
            uploadRoot = storage.getUploadDir().toRealPath();
        } catch (Exception ex) {
            throw new ServletException("无法初始化上传图片 Servlet", ex);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || !pathInfo.startsWith("/") || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        // 只取单级文件名；任何斜杠、反斜杠、".." 或白名单外字符都会被拒绝
        String fileName = pathInfo.substring(1);
        if (!FileStorageService.isStoredFilename(fileName)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path candidate = uploadRoot.resolve(fileName).normalize();
        if (!candidate.startsWith(uploadRoot)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path realFile;
        try {
            realFile = candidate.toRealPath();
            if (!realFile.startsWith(uploadRoot) || !Files.isRegularFile(realFile)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } catch (NoSuchFileException ex) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType = contentTypeOf(fileName);
        if (contentType == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType(contentType);
        // CharacterEncodingFilter 会为响应预设 UTF-8；图片不需要 charset，直接覆盖原始 Content-Type
        response.setHeader("Content-Type", contentType);
        response.setContentLengthLong(Files.size(realFile));
        response.setHeader("Cache-Control", "public, max-age=86400");
        response.setHeader("X-Content-Type-Options", "nosniff");
        Files.copy(realFile, response.getOutputStream());
    }

    private static String contentTypeOf(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        return null;
    }
}
