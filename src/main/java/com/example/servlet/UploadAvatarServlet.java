package com.example.servlet;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet("/uploadAvatar")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024) // 限制5MB
public class UploadAvatarServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(UploadAvatarServlet.class.getName());
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Set.of("jpg", "jpeg", "png", "gif", "webp"));

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=utf-8");

        try {
            User user = (User) req.getSession().getAttribute("user");
            if (user == null) {
                resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
                return;
            }

            Part part = req.getPart("avatar");
            if (part == null || part.getSize() == 0) {
                resp.getWriter().print("{\"success\":false,\"message\":\"请选择要上传的头像文件\"}");
                return;
            }
            String submittedFileName = part.getSubmittedFileName();
            if (submittedFileName == null) {
                resp.getWriter().print("{\"success\":false,\"message\":\"文件名无效\"}");
                return;
            }
            // 防止路径遍历
            String cleanFileName = new File(submittedFileName).getName();
            String ext = "";
            int dotIndex = cleanFileName.lastIndexOf('.');
            if (dotIndex > 0) {
                ext = cleanFileName.substring(dotIndex + 1).toLowerCase();
            }
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                resp.getWriter().print("{\"success\":false,\"message\":\"仅支持 JPG/PNG/GIF/WebP 格式的头像\"}");
                return;
            }
            String fileName = UUID.randomUUID() + "." + ext;
            String savePath = getServletContext().getRealPath("/uploads");
            File dir = new File(savePath);
            if (!dir.exists()) dir.mkdirs();
            part.write(savePath + File.separator + fileName);
            String avatarUrl = "uploads/" + fileName;

            try (SqlSession session = MyBatisUtil.openSession()) {
                UserMapper mapper = session.getMapper(UserMapper.class);
                User updateInfo = new User();
                updateInfo.setAccount(user.getAccount());
                updateInfo.setAvatar(avatarUrl);
                mapper.updateUser(updateInfo);
                session.commit();
                user.setAvatar(avatarUrl);
            }

            resp.getWriter().print("{\"success\":true,\"avatarUrl\":\"" + avatarUrl + "\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "头像上传失败", e);
            try { resp.getWriter().print("{\"success\":false,\"message\":\"上传失败，请检查文件格式和大小\"}"); } catch (IOException ignored) {}
        }
    }
}