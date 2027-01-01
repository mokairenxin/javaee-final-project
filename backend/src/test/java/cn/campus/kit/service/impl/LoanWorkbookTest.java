package cn.campus.kit.service.impl;

import cn.campus.kit.entity.LoanStatus;
import cn.campus.kit.vo.LoanVO;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoanWorkbookTest {
    @Test
    void preservesTypesAndTreatsUserContentAsText() throws IOException {
        LoanVO row = new LoanVO();
        row.id = 1;
        row.quantity = 2;
        row.status = LoanStatus.RETURNING;
        row.user = new LoanVO.Borrower();
        row.user.name = "王同学";
        row.equipment = new LoanVO.Item();
        row.equipment.code = "CAM-01";
        row.dueDate = LocalDate.of(2027, 2, 4);
        row.purpose = "=1+2";
        byte[] bytes = LoanWorkbook.create(List.of(row));
        try (var book = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            var result = book.getSheet("借还记录").getRow(1);
            assertEquals("王同学", result.getCell(2).getStringCellValue());
            assertEquals("CAM-01", result.getCell(3).getStringCellValue());
            assertEquals(2.0, result.getCell(5).getNumericCellValue());
            assertEquals("待验收", result.getCell(6).getStringCellValue());
            assertEquals(row.dueDate, result.getCell(7).getLocalDateTimeCellValue().toLocalDate());
            assertEquals(CellType.STRING, result.getCell(11).getCellType());
            assertEquals("=1+2", result.getCell(11).getStringCellValue());
        }
    }
}
