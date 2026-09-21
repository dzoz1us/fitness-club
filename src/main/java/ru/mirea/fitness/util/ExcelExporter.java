package ru.mirea.fitness.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import ru.mirea.fitness.model.MembershipApplication;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class ExcelExporter {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private ExcelExporter() {}

    public static void exportApplications(List<MembershipApplication> apps, String filePath)
            throws IOException {

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Заявки");
            String[] headers = {"ID","Клиент","Email клиента","Тип абонемента",
                    "Статус","Цена","Дата начала","Создана","Комментарий"};

            CellStyle headerStyle = wb.createCellStyle();
            Font bold = wb.createFont();
            bold.setBold(true);
            headerStyle.setFont(bold);

            Row h = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell c = h.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headerStyle);
            }

            int r = 1;
            for (MembershipApplication a : apps) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(a.getId());
                row.createCell(1).setCellValue(a.getClientName() == null ? "" : a.getClientName());
                row.createCell(2).setCellValue(String.valueOf(a.getClientId()));
                row.createCell(3).setCellValue(a.getType().getTitle());
                row.createCell(4).setCellValue(a.getStatus().getTitle());
                row.createCell(5).setCellValue(
                        a.getPrice() == null ? 0 : a.getPrice().doubleValue());
                row.createCell(6).setCellValue(a.getStartDate().format(DATE_FMT));
                row.createCell(7).setCellValue(
                        a.getCreatedAt() == null ? "" : a.getCreatedAt().toString());
                row.createCell(8).setCellValue(a.getComment() == null ? "" : a.getComment());
            }

            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            try (FileOutputStream out = new FileOutputStream(filePath)) {
                wb.write(out);
            }
        }
    }
}