package com.pms.common.utils;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class ExcelUtils {

    public static <T> void export(HttpServletResponse response, String fileName, String sheetName, Class<T> head, List<T> data) {
        if (response == null || data == null) {
            return;
        }
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8") + ".xlsx");
            EasyExcel.write(response.getOutputStream(), head)
                    .sheet(sheetName != null ? sheetName : "Sheet1")
                    .doWrite(data);
        } catch (IOException e) {
            log.error("Excel export error: {}", e.getMessage(), e);
        }
    }

    public static <T> List<T> importExcel(byte[] bytes, Class<T> head) {
        if (bytes == null || bytes.length == 0) {
            return new ArrayList<>();
        }
        List<T> result = new ArrayList<>();
        try {
            EasyExcel.read(new java.io.ByteArrayInputStream(bytes), head, new ReadListener<T>() {
                @Override
                public void invoke(T data, AnalysisContext context) {
                    result.add(data);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    log.info("Excel import completed, total rows: {}", result.size());
                }

                @Override
                public void onException(Exception exception, AnalysisContext context) {
                    log.error("Excel import error at row {}", context.readRowHolder().getRowIndex(), exception);
                }
            }).sheet().doRead();
        } catch (Exception e) {
            log.error("Excel import error: {}", e.getMessage(), e);
        }
        return result;
    }
}