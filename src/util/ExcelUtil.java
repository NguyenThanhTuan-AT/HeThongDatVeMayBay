package util;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.ChuyenBay;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtil {

    private static Workbook createWorkbook() {
        Workbook workbook = new XSSFWorkbook();
        workbook.getFontAt(0).setFontName("Arial"); workbook.getFontAt(0).setFontHeightInPoints((short)11);
        return workbook;
    }
    private static CellStyle headerStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setFontName("Arial"); font.setFontHeightInPoints((short)11); font.setBold(true); style.setFont(font); return style;
    }
    private static CellStyle moneyStyle(Workbook workbook) {
        CellStyle style=workbook.createCellStyle(); style.setDataFormat(workbook.createDataFormat().getFormat("#,##0.## \"VNĐ\"")); return style;
    }
    private static CellStyle dateStyle(Workbook workbook) {
        CellStyle style=workbook.createCellStyle(); style.setDataFormat(workbook.createDataFormat().getFormat("dd/mm/yyyy hh:mm")); return style;
    }


    public static void xuatFileExcelChuyenBay(List<ChuyenBay> danhSach, String tenFile) {
        // Định dạng thời gian để hiển thị trong Excel
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        // Tạo một workbook (file Excel) mới
        try (Workbook workbook = createWorkbook()) {
            CellStyle money = moneyStyle(workbook);
            CellStyle date = dateStyle(workbook);
            // Tạo một trang tính (sheet) trong file Excel
            Sheet sheet = workbook.createSheet("Danh Sách Chuyến Bay");

            // --- Tạo Tiêu đề cho các cột ---
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Số Hiệu CB", "Số Hiệu MB", "Điểm Đi", "Điểm Đến",
                "Thời Gian Đi", "Thời Gian Đến", "Ghế Thường", "Ghế TG",
                "Giá Phổ Thông", "Giá Thương Gia", "Vé Đã Bán"};

            // --- SỬA LỖI TẠI ĐÂY ---
            // 1. Tạo CellStyle
            CellStyle headerCellStyle = headerStyle(workbook);

            // Ghi tên các cột vào dòng đầu tiên và áp dụng style
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // --- Ghi dữ liệu của từng chuyến bay ---
            int rowNum = 1;
            for (ChuyenBay cb : danhSach) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(cb.getSoHieuChuyenBay());
                row.createCell(1).setCellValue(cb.getSoHieuMayBay());
                row.createCell(2).setCellValue(cb.getDiemDi());
                row.createCell(3).setCellValue(cb.getDiemDen());
                Cell departure = row.createCell(4); departure.setCellValue(cb.getThoiGianDi()); departure.setCellStyle(date);
                Cell arrival = row.createCell(5); arrival.setCellValue(cb.getThoiGianDen()); arrival.setCellStyle(date);
                row.createCell(6).setCellValue(cb.getSoPhoThong());
                row.createCell(7).setCellValue(cb.getSoThuongGia());
                Cell economy = row.createCell(8); economy.setCellValue(cb.getGiaPhoThong()); economy.setCellStyle(money);
                Cell business = row.createCell(9); business.setCellValue(cb.getGiaThuongGia()); business.setCellStyle(money);
                row.createCell(10).setCellValue(cb.getSoVeDaBan());
            }

            // Tự động điều chỉnh kích thước các cột cho vừa với nội dung
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ghi workbook ra file
            try (FileOutputStream fileOut = new FileOutputStream(tenFile)) {
                workbook.write(fileOut);
                System.out.println("Xuất file Excel '" + tenFile + "' thành công!");
            }

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Có lỗi khi xuất file Excel: " + e.getMessage(), e);
        }
    }

    public static void xuatFileExcelHanhKhach(List<model.HanhKhach> danhSach, String tenFile) {
        try (Workbook workbook = createWorkbook()) {
            Sheet sheet = workbook.createSheet("Danh Sách Hành Khách");

            // --- Tạo Tiêu đề ---
            Row headerRow = sheet.createRow(0);
            String[] columns = {"CCCD", "Họ Tên", "Danh sách Mã vé"};

            CellStyle headerCellStyle = headerStyle(workbook);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // --- Ghi dữ liệu ---
            int rowNum = 1;
            for (model.HanhKhach hk : danhSach) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(hk.getCccd());
                row.createCell(1).setCellValue(hk.getHoTen());
                // Gộp danh sách mã vé thành một chuỗi duy nhất
                row.createCell(2).setCellValue(String.join(", ", hk.getDanhSachMaVe()));
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ghi ra file
            try (FileOutputStream fileOut = new FileOutputStream(tenFile)) {
                workbook.write(fileOut);
                System.out.println("Xuất file Excel '" + tenFile + "' thành công!");
            }
        } catch (IOException e) {
            throw new RuntimeException("Có lỗi khi xuất file Excel: " + e.getMessage(), e);
        }
    }

    public static void xuatFileExcelVeMayBay(List<model.VeMayBay> danhSach, model.QuanLyChung quanLy, String tenFile) {
        try (Workbook workbook = createWorkbook()) {
            CellStyle money = moneyStyle(workbook);
            Sheet sheet = workbook.createSheet("Danh Sách Vé Máy Bay");

            // --- Tạo Tiêu đề ---
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Mã Vé", "Số Hiệu CB", "Hạng Vé", "CCCD Hành Khách", "Tên Hành Khách", "Giá Vé"};

            CellStyle headerCellStyle = headerStyle(workbook);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // --- Ghi dữ liệu ---
            int rowNum = 1;
            for (model.VeMayBay ve : danhSach) {
                Row row = sheet.createRow(rowNum++);

                // Tra cứu thông tin liên quan
                model.HanhKhach hk = quanLy.timHanhKhach(ve.getCccdHanhKhach());
                model.ChuyenBay cb = quanLy.timChuyenBay(ve.getSoHieuChuyenBay());

                String tenHanhKhach = (hk != null) ? hk.getHoTen() : "Không tìm thấy";
                double giaVe = 0;
                if (cb != null) {
                    giaVe = quanLy.giaVe(ve);
                }

                row.createCell(0).setCellValue(ve.getMaVe());
                row.createCell(1).setCellValue(ve.getSoHieuChuyenBay());
                row.createCell(2).setCellValue(ve.getHangVe().toString());
                row.createCell(3).setCellValue(ve.getCccdHanhKhach());
                row.createCell(4).setCellValue(tenHanhKhach);
                Cell fare = row.createCell(5); fare.setCellValue(giaVe); fare.setCellStyle(money);
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ghi ra file
            try (FileOutputStream fileOut = new FileOutputStream(tenFile)) {
                workbook.write(fileOut);
                System.out.println("Xuất file Excel '" + tenFile + "' thành công!");
            }
        } catch (IOException e) {
            throw new RuntimeException("Có lỗi khi xuất file Excel: " + e.getMessage(), e);
        }
    }

    public static void xuatFileExcelMayBay(List<model.MayBay> danhSach, String tenFile) {
        try (Workbook workbook = createWorkbook()) {
            Sheet sheet = workbook.createSheet("Danh Sách Máy Bay");

            // --- Tạo Tiêu đề ---
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Số Hiệu Máy Bay", "Mã Hãng"};

            CellStyle headerCellStyle = headerStyle(workbook);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // --- Ghi dữ liệu ---
            int rowNum = 1;
            for (model.MayBay mb : danhSach) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(mb.getSoHieuMayBay());
                row.createCell(1).setCellValue(mb.getMaHang());
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ghi ra file
            try (FileOutputStream fileOut = new FileOutputStream(tenFile)) {
                workbook.write(fileOut);
                System.out.println("Xuất file Excel '" + tenFile + "' thành công!");
            }
        } catch (IOException e) {
            throw new RuntimeException("Có lỗi khi xuất file Excel: " + e.getMessage(), e);
        }
    }

    public static void xuatFileExcelTaiKhoan(List<model.TaiKhoan> danhSach, String tenFile) {
        try (Workbook workbook = createWorkbook()) {
            Sheet sheet = workbook.createSheet("Danh Sách Tài Khoản");

            // --- Tạo Tiêu đề ---
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Tên đăng nhập", "Loại tài khoản", "Họ tên", "CCCD"};

            CellStyle headerCellStyle = headerStyle(workbook);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // --- Ghi dữ liệu ---
            int rowNum = 1;
            for (model.TaiKhoan tk : danhSach) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(tk.getTenDangNhap());
                row.createCell(1).setCellValue(tk.getLoaiTaiKhoan().toString());
                // Kiểm tra null cho họ tên và cccd vì tài khoản admin có thể không có
                row.createCell(2).setCellValue(tk.getHoTen() != null ? tk.getHoTen() : "");
                row.createCell(3).setCellValue(tk.getCccd() != null ? tk.getCccd() : "");
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ghi ra file
            try (FileOutputStream fileOut = new FileOutputStream(tenFile)) {
                workbook.write(fileOut);
                System.out.println("Xuất file Excel '" + tenFile + "' thành công!");
            }
        } catch (IOException e) {
            throw new RuntimeException("Có lỗi khi xuất file Excel: " + e.getMessage(), e);
        }
    }

    public static void xuatFileExcelThongKe(javax.swing.table.TableModel tableModel, String tenFile) {
        try (Workbook workbook = createWorkbook()) {
            CellStyle money = moneyStyle(workbook);
            CellStyle date = dateStyle(workbook);
            Sheet sheet = workbook.createSheet("Báo Cáo Doanh Thu");

            // --- Tạo Tiêu đề ---
            Row headerRow = sheet.createRow(0);
            CellStyle headerCellStyle = headerStyle(workbook);

            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(tableModel.getColumnName(i)); // Lấy tên cột từ TableModel
                cell.setCellStyle(headerCellStyle);
            }

            // --- Ghi dữ liệu từ TableModel ---
            int rowNum = 1;
            double total = 0;
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Row row = sheet.createRow(rowNum++);
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    Object value = tableModel.getValueAt(i, j);
                    Cell cell = row.createCell(j);
                    if (j == 1 && value instanceof Number n) { cell.setCellValue(n.doubleValue()); cell.setCellStyle(money); total += n.doubleValue(); }
                    else if (j == 1) throw new IllegalArgumentException("Doanh thu phải là dữ liệu số.");
                    else if (j == 0 && value instanceof java.time.LocalDate d) { cell.setCellValue(d); cell.setCellStyle(date); }
                    else if(j == 0 && value instanceof String t && t.matches("[0-9]{2}/[0-9]{2}/[0-9]{4}")) { cell.setCellValue(java.time.LocalDate.parse(t, java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu"))); cell.setCellStyle(date); }
                    else cell.setCellValue(value == null ? "" : value.toString());
                }
            }

            // --- Thêm dòng tổng kết ở cuối file ---
            rowNum++; // Tạo một dòng trống
            Row summaryRow = sheet.createRow(rowNum);
            Cell totalLabelCell = summaryRow.createCell(0);
            totalLabelCell.setCellValue("Tổng cộng:");
            totalLabelCell.setCellStyle(headerCellStyle); // In đậm chữ "Tổng cộng"

            Cell totalCell = summaryRow.createCell(1); totalCell.setCellValue(total); totalCell.setCellStyle(money);

            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                sheet.autoSizeColumn(i);
            }

            // Ghi ra file
            try (FileOutputStream fileOut = new FileOutputStream(tenFile)) {
                workbook.write(fileOut);
            }
        } catch (IOException e) {
            throw new RuntimeException("Có lỗi khi xuất file Excel: " + e.getMessage(), e);
        }
    }
}
