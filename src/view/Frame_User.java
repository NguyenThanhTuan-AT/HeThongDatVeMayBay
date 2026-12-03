package view;

import java.awt.CardLayout;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.ChuyenBay;
import model.QuanLyChung;
import model.TaiKhoan;
import model.VeMayBay;

public class Frame_User extends javax.swing.JFrame {

    private CardLayout cardLayout;

    private view.PanelTimKiem_User panelTimKiem;
    private view.PanelKetQuaTimKiem_User panelKetQuaTimKiem;
    private view.PanelThongTinDatVe_User panelThongTinDatVe;
    private view.PanelVeCuaToi_User panelVeCuaToi;
    private VeDaDatFrame veDaDatFrame;
    private ThayDoiMatKhauFrame doiMKFrame;
    private ThayDoiThongTinFrame doiTTFrame;

    // Các đối tượng logic
    private QuanLyChung quanLy;
    private TaiKhoan taiKhoanDangNhap;

    // Biến để lưu thông tin chuyến bay đã chọn
    private int searchQuantity = 1;
    private double searchMin, searchMax;

    public Frame_User(QuanLyChung quanLy, TaiKhoan taiKhoan) {
        this.quanLy = quanLy;
        this.taiKhoanDangNhap = taiKhoan;
        initComponents();

        header.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));
        header.setBorder(null);
        mainContentPanel.setBorder(null);
        setupAllPanelsAndEvents(quanLy);


//        pack();
        refreshGreeting();
        util.UITheme.addThemeMenu(this);
        util.UITheme.sizeWindow(this, 1050, 760);
        this.setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        header = new javax.swing.JPanel();
        panelHeader = new view.PanelHeader_User();
        mainContentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout headerLayout = new javax.swing.GroupLayout(header);
        header.setLayout(headerLayout);
        headerLayout.setHorizontalGroup(
            headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 550, Short.MAX_VALUE)
            .addGroup(headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(headerLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        headerLayout.setVerticalGroup(
            headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 115, Short.MAX_VALUE)
            .addGroup(headerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(headerLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        getContentPane().add(header, java.awt.BorderLayout.PAGE_START);

        javax.swing.GroupLayout mainContentPanelLayout = new javax.swing.GroupLayout(mainContentPanel);
        mainContentPanel.setLayout(mainContentPanelLayout);
        mainContentPanelLayout.setHorizontalGroup(
            mainContentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 550, Short.MAX_VALUE)
        );
        mainContentPanelLayout.setVerticalGroup(
            mainContentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 291, Short.MAX_VALUE)
        );

        getContentPane().add(mainContentPanel, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public void refreshGreeting() { panelHeader.getjL_xinChao().setText("Xin chào, " + (taiKhoanDangNhap.getHoTen() == null ? taiKhoanDangNhap.getTenDangNhap() : taiKhoanDangNhap.getHoTen())); }

    private void setupAllPanelsAndEvents(QuanLyChung quanLy) {
        cardLayout = new CardLayout();
        mainContentPanel.setLayout(cardLayout);

        // Khởi tạo các panel chức năng
        panelTimKiem = new view.PanelTimKiem_User(quanLy);
        panelKetQuaTimKiem = new view.PanelKetQuaTimKiem_User();
        panelThongTinDatVe = new view.PanelThongTinDatVe_User();
        panelVeCuaToi = new view.PanelVeCuaToi_User();

        // Thêm các panel chức năng vào CardLayout
        mainContentPanel.add(panelTimKiem, "timKiem");
        mainContentPanel.add(panelKetQuaTimKiem, "ketQuaTimKiem");
        mainContentPanel.add(panelThongTinDatVe, "thongTinDatVe");
        mainContentPanel.add(panelVeCuaToi, "veCuaToi");

        // Hiển thị màn hình tìm kiếm đầu tiên
        cardLayout.show(mainContentPanel, "timKiem");

        // Gắn các sự kiện cho các nút
        setupEvents();
    }

    private void setupEvents() {
        // Sự kiện trên header
        panelHeader.getJbTrangChu().addActionListener(e -> {
            cardLayout.show(mainContentPanel, "timKiem");
        });
        panelHeader.getJbVeCuaToi().addActionListener(e -> {
            hienThiVeCuaToi();
            cardLayout.show(mainContentPanel, "veCuaToi");
        });
        panelHeader.getJbDangXuat().addActionListener(e -> {
            if (doiMKFrame != null) doiMKFrame.dispose();
            if (doiTTFrame != null) doiTTFrame.dispose();
            if (veDaDatFrame != null) veDaDatFrame.dispose();
            this.dispose();
            new DangNhapFrame().setVisible(true);
        });

        // Sự kiện cho nút Đổi mật khẩu
        panelHeader.getjB_doiMatKhau().addActionListener(e -> {
            // Tạo và hiển thị Frame đổi mật khẩu
            // Truyền vào đối tượng quanLy và taiKhoan hiện tại
            if (doiMKFrame == null || !doiMKFrame.isDisplayable()) doiMKFrame = new ThayDoiMatKhauFrame(quanLy, taiKhoanDangNhap, this);
            doiMKFrame.setVisible(true); doiMKFrame.toFront();
        });

        // Sự kiện cho nút Sửa thông tin
        panelHeader.getjB_suaThongTin().addActionListener(e -> {
            // Tạo và hiển thị Frame sửa thông tin
            if (doiTTFrame == null || !doiTTFrame.isDisplayable()) doiTTFrame = new ThayDoiThongTinFrame(quanLy, taiKhoanDangNhap, this);
            doiTTFrame.setVisible(true); doiTTFrame.toFront();
        });

        // Sự kiện trên panel tìm kiếm
        panelTimKiem.getjB_timKiem().addActionListener(e -> { if (timKiemChuyenBay()) cardLayout.show(mainContentPanel, "ketQuaTimKiem"); });

        // Sự kiện trên panel kết quả tìm kiếm
        panelKetQuaTimKiem.getJbQuayLai().addActionListener(e -> {
            cardLayout.show(mainContentPanel, "timKiem");
        });
        panelKetQuaTimKiem.getJbChonCB().addActionListener(e -> {
            int selectedRow = panelKetQuaTimKiem.getJTable_KetQua().getSelectedRow();
            if (selectedRow != -1) {
                String soHieuChuyenBayDaChon = (String) panelKetQuaTimKiem.getJTable_KetQua().getValueAt(selectedRow, 0);
                ChuyenBay cb = quanLy.timChuyenBay(soHieuChuyenBayDaChon);
                if (cb != null) {
                    panelThongTinDatVe.setThongTinChuyenBay(cb, quanLy);
                    panelThongTinDatVe.setOptions(searchQuantity, searchMin, searchMax);
                    panelThongTinDatVe.getjT_hoTen().setText(taiKhoanDangNhap.getHoTen());
                    panelThongTinDatVe.getjT_CCCD().setText(taiKhoanDangNhap.getCccd());
                    cardLayout.show(mainContentPanel, "thongTinDatVe");

                }
            } else {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một chuyến bay.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        });

        // Sự kiện trên panel thông tin đặt vé
        panelThongTinDatVe.getjB_quayLai().addActionListener(e -> {
            cardLayout.show(mainContentPanel, "ketQuaTimKiem");

        });
        panelThongTinDatVe.getjB_xacNhan().addActionListener(e -> {
            datVe();
        });

        // Sự kiện trên panel Vé của tôi
        panelVeCuaToi.getJTable().addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(evt)) {

                    int selectedRow = panelVeCuaToi.getJTable().getSelectedRow();

                    // 1. Xử lý khi có 1 hàng được chọn (logic cũ để bật/tắt nút)
                    if (selectedRow != -1) {


                        // 2. Xử lý khi người dùng nháy đúp chuột
                        if (evt.getClickCount() == 2) {
                            String maVe = panelVeCuaToi.getJTable().getValueAt(selectedRow, 0).toString();
                            hienThiChiTietVe(maVe);
                        }
                    }
                }
            }
        });

        panelVeCuaToi.getJTable().getSelectionModel().addListSelectionListener(e -> {
            int row = panelVeCuaToi.getJTable().getSelectedRow();
            VeMayBay v = row < 0 ? null : quanLy.timVe(String.valueOf(panelVeCuaToi.getJTable().getValueAt(row,0)));
            ChuyenBay flight = v == null ? null : quanLy.timChuyenBay(v.getSoHieuChuyenBay());
            panelVeCuaToi.getjB_xoaVe().setEnabled(quanLy.coQuyenXemVe(taiKhoanDangNhap.getCccd(), v) && flight != null && flight.getThoiGianDi().isAfter(java.time.LocalDateTime.now()));
        });
        panelVeCuaToi.getjB_xoaVe().addActionListener(e -> {
            int selectedRow = panelVeCuaToi.getJTable().getSelectedRow();
            if (selectedRow != -1) {
                String maVe = panelVeCuaToi.getJTable().getValueAt(selectedRow, 0).toString();

                int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa vé '" + maVe + "' không?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

                if (choice == JOptionPane.YES_OPTION) {
                    VeMayBay selected = quanLy.timVe(maVe);
                    if (selected == null || !quanLy.coQuyenXemVe(taiKhoanDangNhap.getCccd(), selected)) return;
                    try { quanLy.huyVeCuaNguoiDat(taiKhoanDangNhap.getCccd(), maVe); }
                    catch (RuntimeException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể hủy vé", JOptionPane.ERROR_MESSAGE); return; }
                    JOptionPane.showMessageDialog(this, "Xóa vé thành công!");
                    hienThiVeCuaToi(); // Cập nhật lại bảng
                }
            }
        });

        panelHeader.getJbHoTro().addActionListener(e -> {
            // Sử dụng HTML để định dạng văn bản cho đẹp hơn (xuống dòng, in đậm...)
            String hoTroMessage = "<html>"
                    + "<b>Cần giúp đỡ? Vui lòng liên hệ với chúng tôi qua:</b><br><br>"
                    + "<b>- Email:</b> (liên hệ nhóm đồ án)<br>"
                    + "<b>- Hotline:</b> (không có tổng đài thật)<br><br>"
                    + "<hr>" // Thêm một đường kẻ ngang
                    + "<b>Câu hỏi thường gặp (FAQ):</b><br><br>"
                    + "<b>1. Làm thế nào để hủy vé?</b><br>"
                    + "&nbsp;&nbsp;&nbsp;<i>- Vào mục 'Vé của tôi', chọn vé cần hủy và nhấn nút 'Xóa vé'.</i><br><br>"
                    + "<b>2. Làm thế nào để đổi mật khẩu hoặc thông tin cá nhân?</b><br>"
                    + "&nbsp;&nbsp;&nbsp;<i>- Nhấn vào tên của bạn ở góc trên và chọn chức năng tương ứng.</i>"
                    + "</html>";

            // Hiển thị cửa sổ thông báo
            JOptionPane.showMessageDialog(this,
                    hoTroMessage,
                    "Thông tin Hỗ trợ",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private boolean timKiemChuyenBay() {
        String diemDi = panelTimKiem.getjT_diemDi().getText().trim();
        String diemDen = panelTimKiem.getjT_diemDen().getText().trim();
        java.util.Date date = panelTimKiem.getjDateChooser1().getDate();
        int soVeCanMua = (int) panelTimKiem.getjSpinner_soVe().getValue();

        if (diemDi.isEmpty() || diemDen.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Điểm đi và Điểm đến.", "Thiếu thông tin", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        double min, max;
        try { min = panelTimKiem.minPrice(); max = panelTimKiem.maxPrice(); if (!Double.isFinite(min) || min < 0 || max < min || Double.isNaN(max)) throw new NumberFormatException(); }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this,"Khoảng giá không hợp lệ."); return false; }
        searchQuantity = soVeCanMua; searchMin = min; searchMax = max;
        String airline = panelTimKiem.airlineFilter();
        LocalDate ngayTimKiem;
        String thongTinNgay;

        // Nếu người dùng có chọn một ngày cụ thể
        if (date != null) {
            ngayTimKiem = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            thongTinNgay = "Ngày: " + ngayTimKiem.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } else {
            // Nếu người dùng KHÔNG chọn ngày, mặc định tìm từ ngày hôm nay
            ngayTimKiem = LocalDate.now();
            thongTinNgay = "Tìm kiếm các chuyến bay gần nhất";
        }

        // Lọc danh sách chuyến bay bằng Java Stream
        List<ChuyenBay> ketQuaTimKiem = quanLy.getDanhSachChuyenBay().stream()
                .filter(cb -> util.SearchText.normalize(cb.getDiemDi()).equals(util.SearchText.normalize(diemDi)))
                .filter(cb -> util.SearchText.normalize(cb.getDiemDen()).equals(util.SearchText.normalize(diemDen)))
                .filter(cb -> cb.getThoiGianDi().isAfter(java.time.LocalDateTime.now()))
                .filter(cb -> cb.getThoiGianDi().getHour() >= (int) panelTimKiem.getjSpinner_gioDi().getValue())
                // Lọc những chuyến còn đủ vé
                .filter(cb -> airline.isEmpty() || airline.equals(quanLy.maHangCuaChuyenBay(cb)))
                .filter(cb -> (cb.getSoPhoThong()-cb.getSoVeDaBanPhoThong() >= soVeCanMua && cb.getGiaPhoThong() >= min && cb.getGiaPhoThong() <= max)
                        || (cb.getSoThuongGia()-cb.getSoVeDaBanThuongGia() >= soVeCanMua && cb.getGiaThuongGia() >= min && cb.getGiaThuongGia() <= max))
                // Lọc theo ngày:
                //  - Nếu người dùng chọn ngày, chỉ tìm chuyến bay TRONG ngày đó.
                //  - Nếu không, tìm chuyến bay TỪ ngày hôm nay TRỞ VỀ SAU.
                .filter(cb -> {
                    if (date != null) {
                        return cb.getThoiGianDi().toLocalDate().equals(ngayTimKiem);
                    } else {
                        return !cb.getThoiGianDi().toLocalDate().isBefore(ngayTimKiem);
                    }
                })
                // 4. SẮP XẾP KẾT QUẢ THEO THỜI GIAN ĐI SỚM NHẤT
                .sorted(Comparator.comparing(ChuyenBay::getThoiGianDi))
                .collect(Collectors.toList());

        // Hiển thị kết quả lên bảng
        DefaultTableModel model = (DefaultTableModel) panelKetQuaTimKiem.getJTable_KetQua().getModel();
        model.setRowCount(0); // Xóa dữ liệu cũ

        // Cập nhật thông tin tìm kiếm trên panel kết quả
        panelKetQuaTimKiem.getjL_diaDiem().setText(diemDi + " -> " + diemDen);
        panelKetQuaTimKiem.getjL_thoiGian().setText(thongTinNgay);

        if (ketQuaTimKiem.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy chuyến bay nào phù hợp.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } else {
            for (ChuyenBay cb : ketQuaTimKiem) {
                Object[] row = new Object[]{
                    cb.getSoHieuChuyenBay(),
                    quanLy.maHangCuaChuyenBay(cb),
                    cb.getThoiGianDi().format(util.DateTimeUtil.DATE_TIME_FORMATTER),
                    cb.getThoiGianDen().format(util.DateTimeUtil.DATE_TIME_FORMATTER),
                    cb.tongSoCho() - cb.getSoVeDaBan(),
                    cb.getGiaPhoThong(),
                    cb.getGiaThuongGia()
                };
                model.addRow(row);
            }
        }
        return true;
    }

    private void datVe() {
        ChuyenBay cb = panelThongTinDatVe.getChuyenBayHienTai();
        if (cb != null) {
            String hangVe = (String) panelThongTinDatVe.getjComboBox_hangVe().getSelectedItem();
            if (hangVe == null) return;
            VeMayBay.HangVe hangVeEnum = "Phổ thông".equals(hangVe) ? VeMayBay.HangVe.PHO_THONG : VeMayBay.HangVe.THUONG_GIA;

            try {
                int count = searchQuantity;
                java.util.List<model.HanhKhach> guests = new java.util.ArrayList<>();
                guests.add(new model.HanhKhach(taiKhoanDangNhap.getCccd(), taiKhoanDangNhap.getHoTen()));
                if (count > 1) {
                    javax.swing.JPanel fields = new javax.swing.JPanel(new java.awt.GridLayout(0, 2, 8, 6));
                    java.util.List<javax.swing.JTextField> names = new java.util.ArrayList<>(), ids = new java.util.ArrayList<>();
                    for (int i=2; i<=count; i++) {
                        var name = new javax.swing.JTextField(18); var id = new javax.swing.JTextField(14); names.add(name); ids.add(id);
                        fields.add(new javax.swing.JLabel("Họ tên khách " + i)); fields.add(name); fields.add(new javax.swing.JLabel("CCCD khách " + i)); fields.add(id);
                    }
                    javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(fields); scroll.setPreferredSize(new java.awt.Dimension(420, Math.min(400, count*68)));
                    if (JOptionPane.showConfirmDialog(this, scroll, "Thông tin hành khách đi cùng", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
                    for(int i=0;i<names.size();i++) guests.add(new model.HanhKhach(ids.get(i).getText().trim(),names.get(i).getText().trim()));
                }
                quanLy.datNhieuVe(taiKhoanDangNhap.getCccd(), cb.getSoHieuChuyenBay(), hangVeEnum, guests);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể đặt vé", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this, "Đặt vé thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);

            hienThiVeCuaToi();
            cardLayout.show(mainContentPanel, "veCuaToi");

        } else {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin chuyến bay đã chọn. Vui lòng quay lại màn hình tìm kiếm.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void hienThiVeCuaToi() {
        panelVeCuaToi.loadDataToTable(quanLy, taiKhoanDangNhap.getCccd());
    }

    private void hienThiChiTietVe(String maVe) {
        if (veDaDatFrame == null || !veDaDatFrame.isShowing()) {
            VeMayBay veCanXem = quanLy.timVe(maVe);
            if (veCanXem != null && quanLy.coQuyenXemVe(taiKhoanDangNhap.getCccd(), veCanXem)) {
                veDaDatFrame = new VeDaDatFrame(this, quanLy, veCanXem);
                veDaDatFrame.setVisible(true);
            }
        } else {
            veDaDatFrame.toFront();
        }
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel header;
    private javax.swing.JPanel mainContentPanel;
    private view.PanelHeader_User panelHeader;
    // End of variables declaration//GEN-END:variables
}
