package cn.campus.kit.service.impl;

import cn.campus.kit.vo.LoanVO;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/** 构建借还台账，日期和数量保留 Excel 数据类型，用户文本不解释为公式。 */
final class LoanWorkbook {
    private static final String[] HEADERS = {
            "借用单号", "账号", "姓名", "器材编号", "器材名称", "数量", "状态", "应还日期",
            "申请时间", "最近变更", "存放地点", "用途", "备注"
    };
    private static final int[] WIDTHS = {14, 18, 16, 18, 24, 10, 14, 16, 23, 23, 22, 36, 36};

    private LoanWorkbook() {}

    static byte[] create(List<LoanVO> records) throws IOException {
        try (XSSFWorkbook book = new XSSFWorkbook(); var buffer = new ByteArrayOutputStream()) {
            var sheet = book.createSheet("借还记录");
            sheet.createFreezePane(0, 1);
            sheet.setAutoFilter(new CellRangeAddress(0, records.size(), 0, HEADERS.length - 1));
            var heading = book.createCellStyle();
            heading.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
            heading.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            var font = book.createFont();
            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());
            heading.setFont(font);
            var header = sheet.createRow(0);
            header.setHeightInPoints(24);
            for (int i = 0; i < HEADERS.length; i++) {
                sheet.setColumnWidth(i, WIDTHS[i] * 256);
                header.createCell(i).setCellValue(HEADERS[i]);
                header.getCell(i).setCellStyle(heading);
            }
            var date = book.createCellStyle();
            date.setDataFormat(book.createDataFormat().getFormat("yyyy-mm-dd"));
            var dateTime = book.createCellStyle();
            dateTime.setDataFormat(book.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));
            int index = 1;
            for (LoanVO record : records) {
                writeRow(sheet.createRow(index++), record, date, dateTime);
            }
            book.write(buffer);
            return buffer.toByteArray();
        }
    }

    private static void writeRow(Row row, LoanVO loan, CellStyle date, CellStyle dateTime) {
        row.createCell(0).setCellValue(Long.toString(loan.id));
        row.createCell(1).setCellValue(loan.user.username);
        row.createCell(2).setCellValue(loan.user.name);
        row.createCell(3).setCellValue(loan.equipment.code);
        row.createCell(4).setCellValue(loan.equipment.name);
        row.createCell(5).setCellValue(loan.quantity);
        row.createCell(6).setCellValue(loan.status.label());
        row.createCell(7).setCellValue(loan.dueDate);
        row.getCell(7).setCellStyle(date);
        row.createCell(8).setCellValue(loan.createdAt);
        row.getCell(8).setCellStyle(dateTime);
        row.createCell(9).setCellValue(loan.updatedAt);
        row.getCell(9).setCellStyle(dateTime);
        row.createCell(10).setCellValue(loan.equipment.location);
        row.createCell(11).setCellValue(loan.purpose);
        row.createCell(12).setCellValue(loan.remark);
    }
}
