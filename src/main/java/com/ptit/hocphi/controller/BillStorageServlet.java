package com.ptit.hocphi.controller;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet(name = "BillStorageServlet", urlPatterns = {"/storage/bills/*"})
public class BillStorageServlet extends HttpServlet {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final Gson GSON = new Gson();

    public static File getStorageDir() {
        File dir = new File(System.getProperty("user.home"), "QuanLyHocPhi_Uploads" + File.separator + "bills");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * Converts any base64 data:image/... entries into real image files stored on disk
     * and returns compact relative paths (e.g. "storage/bills/m3x9k1a2.jpg") that fit
     * comfortably inside VARCHAR(255) DUONG_DAN_ANH_BILL.
     */
    public static String saveBillImages(String rawInput) throws IOException {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return null;
        }

        String trimmed = rawInput.trim();
        List<String> items = new ArrayList<>();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                String[] arr = GSON.fromJson(trimmed, String[].class);
                if (arr != null) {
                    for (String s : arr) {
                        if (s != null && !s.trim().isEmpty()) {
                            items.add(s.trim());
                        }
                    }
                }
            } catch (Exception e) {
                items.add(trimmed);
            }
        } else {
            items.add(trimmed);
        }

        if (items.isEmpty()) {
            return null;
        }

        List<String> savedPaths = new ArrayList<>();
        File dir = getStorageDir();

        for (String item : items) {
            if (item.startsWith("data:image/")) {
                int commaIdx = item.indexOf(',');
                if (commaIdx < 0) {
                    throw new IOException("Dữ liệu ảnh base64 không hợp lệ.");
                }
                String header = item.substring(0, commaIdx).toLowerCase();
                String base64Data = item.substring(commaIdx + 1).replaceAll("\\s+", "");

                String ext = "jpg";
                if (header.contains("image/png")) ext = "png";
                else if (header.contains("image/webp")) ext = "webp";
                else if (header.contains("image/gif")) ext = "gif";
                else if (header.contains("image/bmp")) ext = "bmp";

                byte[] bytes;
                try {
                    bytes = Base64.getDecoder().decode(base64Data);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Không thể giải mã dữ liệu hình ảnh.", e);
                }

                String shortId = Long.toString(System.currentTimeMillis(), 36)
                        + Integer.toString(SEQ.getAndIncrement() % 1296, 36);
                String fileName = shortId + "." + ext;
                File outFile = new File(dir, fileName);
                Files.write(outFile.toPath(), bytes);

                savedPaths.add("storage/bills/" + fileName);
            } else {
                savedPaths.add(item);
            }
        }

        if (savedPaths.isEmpty()) {
            return null;
        }
        if (savedPaths.size() == 1) {
            return savedPaths.get(0);
        }
        return GSON.toJson(savedPaths);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String fileName = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        if (fileName.isEmpty() || fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        File file = new File(getStorageDir(), fileName);
        if (file.exists() && file.isFile()) {
            resp.setContentType(detectMimeType(fileName));
            resp.setHeader("Cache-Control", "public, max-age=86400");
            resp.setContentLengthLong(file.length());
            try (InputStream in = new FileInputStream(file); OutputStream out = resp.getOutputStream()) {
                in.transferTo(out);
            }
            return;
        }

        // Check static webapp storage path or fallback sample bill SVG for seeded records
        try (InputStream webStream = getServletContext().getResourceAsStream("/storage/bills/" + fileName)) {
            if (webStream != null) {
                resp.setContentType(detectMimeType(fileName));
                webStream.transferTo(resp.getOutputStream());
                return;
            }
        }

        try (InputStream fallback = getServletContext().getResourceAsStream("/assets/bill-sample.svg")) {
            if (fallback != null) {
                resp.setContentType("image/svg+xml");
                fallback.transferTo(resp.getOutputStream());
                return;
            }
        }

        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private String detectMimeType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".bmp")) return "image/bmp";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        return "image/jpeg";
    }
}

