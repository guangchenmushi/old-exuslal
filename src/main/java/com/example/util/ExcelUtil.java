package com.example.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;

import jakarta.servlet.http.HttpServletResponse;

/**
 * EasyExcel 工具类：统一处理 Excel 导入导出
 * 相比 Apache POI，EasyExcel 内存占用极低，适合大文件，OOM 风险小
 */
public class ExcelUtil {

    private ExcelUtil() {}

    /**
     * 设置 Excel 导出响应头
     */
    public static void setDownloadResponse(HttpServletResponse resp, String fileName) throws IOException {
        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20"));
    }

    /**
     * 写入数据到响应流（简单列表）
     */
    public static <T> void write(HttpServletResponse resp, String fileName,
                                  Class<T> headClass, List<T> data) throws IOException {
        setDownloadResponse(resp, fileName);
        try (OutputStream os = resp.getOutputStream()) {
            EasyExcel.write(os, headClass)
                    .useDefaultStyle(false)
                    .sheet("Sheet1")
                    .doWrite(data);
        }
    }

    /**
     * 流式读取 Excel（适合大文件，逐行处理）
     */
    public static <T> List<T> read(InputStream in, Class<T> headClass) {
        List<T> result = new ArrayList<>();
        EasyExcel.read(in, headClass, new ReadListener<T>() {
            @Override
            public void invoke(T data, AnalysisContext context) {
                result.add(data);
            }
            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {}
        }).sheet().doRead();
        return result;
    }

    /**
     * 流式读取 Excel 并逐行回调（用于批量插入）
     */
    public static <T> void readBatch(InputStream in, Class<T> headClass,
                                      int batchSize, Consumer<List<T>> batchConsumer) {
        List<T> batch = new ArrayList<>(batchSize);
        EasyExcel.read(in, headClass, new ReadListener<T>() {
            @Override
            public void invoke(T data, AnalysisContext context) {
                batch.add(data);
                if (batch.size() >= batchSize) {
                    batchConsumer.accept(new ArrayList<>(batch));
                    batch.clear();
                }
            }
            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                if (!batch.isEmpty()) {
                    batchConsumer.accept(batch);
                    batch.clear();
                }
            }
        }).sheet().doRead();
    }
}
