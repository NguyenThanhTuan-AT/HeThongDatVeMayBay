package util;
import java.nio.file.Path;
import javax.swing.table.DefaultTableModel;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
class ExcelUtilTest {
    @TempDir Path temp;
    @Test void exportsNumericRevenueWithoutParsingLocale() throws Exception {
        var model=new DefaultTableModel(new Object[][]{{"FD",1234.56},{"XX",0.44}},new String[]{"Hãng","Doanh thu"});
        Path file=temp.resolve("report.xlsx"); ExcelUtil.xuatFileExcelThongKe(model,file.toString());
        try(var input=java.nio.file.Files.newInputStream(file);var workbook=new XSSFWorkbook(input)) {
            var sheet=workbook.getSheetAt(0);
            assertEquals(1234.56,sheet.getRow(1).getCell(1).getNumericCellValue(),0.001);
            assertEquals(1235.0,sheet.getRow(4).getCell(1).getNumericCellValue(),0.001);
        }
    }
}
