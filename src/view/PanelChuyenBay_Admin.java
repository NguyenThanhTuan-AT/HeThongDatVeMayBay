package view;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.ChuyenBay;
import model.MayBay;
import model.QuanLyChung;

public class PanelChuyenBay_Admin extends BaseAdminPanel<ChuyenBay> {

    private DefaultTableModel tableModel;
    private QuanLyChung quanLy;
    private int currentPage = 1;
    private final int ITEMS_PER_PAGE = 20;
    private List<ChuyenBay> filteredList;

    public PanelChuyenBay_Admin() {
        initComponents();
        jLabel1.setFont(util.UITheme.section());
        this.tableModel = (DefaultTableModel) jTable_dsVeMayBay.getModel();
        this.filteredList = new ArrayList<>();
        jTable_dsVeMayBay.setDefaultRenderer(Object.class, new PastFlightRenderer());

        jComboBox_tieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Tất cả", "Số hiệu CB", "Số hiệu MB", "Điểm đi", "Điểm đến", "Hãng", "Ngày đi (yyyy-MM-dd HH:mm)", "Ngày đến (yyyy-MM-dd HH:mm)", "Còn ghế theo ngày"}));
        jComboBox_tieuChi.addActionListener(e -> { currentPage = 1; updateTableAndPagination(); });

        jT_timKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                currentPage = 1;
                updateTableAndPagination();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                currentPage = 1;
                updateTableAndPagination();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                currentPage = 1;
                updateTableAndPagination();
            }
        });

        jB_dau.addActionListener(e -> {
            currentPage = 1;
            updateTableAndPagination();
        });
        jB_truoc.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                updateTableAndPagination();
            }
        });
        jB_sau.addActionListener(e -> {
            int totalPages = (int) Math.ceil((double) filteredList.size() / ITEMS_PER_PAGE);
            if (currentPage < totalPages) {
                currentPage++;
                updateTableAndPagination();
            }
        });
        jB_cuoi.addActionListener(e -> {
            int totalPages = (int) Math.ceil((double) filteredList.size() / ITEMS_PER_PAGE);
            currentPage = totalPages > 0 ? totalPages : 1;
            updateTableAndPagination();
        });

        jTable_dsVeMayBay.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRowOnView = jTable_dsVeMayBay.getSelectedRow();
                if (selectedRowOnView != -1) {
                    fillFieldsFromTable(selectedRowOnView);
                }
            }
        });

        jTable_dsVeMayBay.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        thietLapChieuRongCot();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        jScrollPane3 = new javax.swing.JScrollPane();
        jTable_dsVeMayBay = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jL_soHieuCB = new javax.swing.JLabel();
        jL_soHieuMB = new javax.swing.JLabel();
        jL_soGhePT = new javax.swing.JLabel();
        jL_diemDi = new javax.swing.JLabel();
        jL_diemDen = new javax.swing.JLabel();
        jL_soGheTG = new javax.swing.JLabel();
        jL_thoiGianDi = new javax.swing.JLabel();
        jL_thoiGianDen = new javax.swing.JLabel();
        jL_giaPT = new javax.swing.JLabel();
        jL_giaTG = new javax.swing.JLabel();
        jComboBox_soHieuCB = new javax.swing.JComboBox<>();
        jDateChooser_ngayDi = new com.toedter.calendar.JDateChooser();
        jDateChooser_ngayDen = new com.toedter.calendar.JDateChooser();
        jT_soHieuCB = new javax.swing.JTextField();
        jT_diemDi = new javax.swing.JTextField();
        jT_diemDen = new javax.swing.JTextField();
        jT_soGhePT = new javax.swing.JTextField();
        jT_giaPT = new javax.swing.JTextField();
        jT_soGheTG = new javax.swing.JTextField();
        jT_giaTG = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jB_them = new javax.swing.JButton();
        jB_sua = new javax.swing.JButton();
        jB_lamMoi = new javax.swing.JButton();
        jB_xoa = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jL_timKiem = new javax.swing.JLabel();
        jComboBox_tieuChi = new javax.swing.JComboBox<>();
        jT_timKiem = new javax.swing.JTextField();
        jL_thongKeVeConLaiTheoNgay = new javax.swing.JLabel();
        jDateChooser_ngayThongKe = new com.toedter.calendar.JDateChooser();
        jB_xemVeConLai = new javax.swing.JButton();
        jB_xuatExcel = new javax.swing.JButton();
        jPanel_South = new javax.swing.JPanel();
        jB_dau = new javax.swing.JButton();
        jB_truoc = new javax.swing.JButton();
        jL_trang = new javax.swing.JLabel();
        jB_sau = new javax.swing.JButton();
        jB_cuoi = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        jTable_dsVeMayBay.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Số hiệu CB", "Số hiệu MB", "Điểm đi", "Điểm đến", "TG đi", "TG đến", "Số ghế PT", "Số ghế TG", "Giá PT", "Giá TG", "Số vé đã bán", "Số vé còn lại"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(jTable_dsVeMayBay);

        add(jScrollPane3, java.awt.BorderLayout.CENTER);

        jPanel1.setLayout(new java.awt.GridBagLayout());

        jL_soHieuCB.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_soHieuCB.setText("Số hiệu chuyến bay : ");

        jL_soHieuMB.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_soHieuMB.setText("Số hiệu máy bay : ");

        jL_soGhePT.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_soGhePT.setText("Số ghế phổ thông : ");

        jL_diemDi.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_diemDi.setText("Điểm đi : ");

        jL_diemDen.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_diemDen.setText("Điểm đến : ");

        jL_soGheTG.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_soGheTG.setText("Số ghế thương gia : ");

        jL_thoiGianDi.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_thoiGianDi.setText(" Thời gian đi : ");

        jL_thoiGianDen.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_thoiGianDen.setText("Thời gian đến : ");

        jL_giaPT.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_giaPT.setText("Giá : ");

        jL_giaTG.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_giaTG.setText("Giá : ");

        jComboBox_soHieuCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jDateChooser_ngayDi.setDateFormatString("dd/MM/yyyy HH:mm");
        jDateChooser_ngayDi.setPreferredSize(new java.awt.Dimension(88, 30));

        jDateChooser_ngayDen.setDateFormatString("dd/MM/yyyy HH:mm");

        jT_soHieuCB.setPreferredSize(new java.awt.Dimension(64, 30));

        jT_diemDi.setPreferredSize(new java.awt.Dimension(64, 30));

        jT_soGhePT.setAutoscrolls(false);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jL_soGhePT, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(jT_soGhePT, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jL_giaPT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jT_giaPT, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jL_soGheTG, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(jT_soGheTG, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jL_giaTG, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(jT_giaTG, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jL_soHieuCB, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jL_soHieuMB, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jComboBox_soHieuCB, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(jL_diemDen, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(jT_diemDen, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(2, 2, 2)
                                .addComponent(jL_thoiGianDen, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(jDateChooser_ngayDen, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jT_soHieuCB, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(jL_diemDi, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(jT_diemDi, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(2, 2, 2)
                                .addComponent(jL_thoiGianDi, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(jDateChooser_ngayDi, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jT_soHieuCB, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)
                    .addComponent(jL_soHieuCB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jL_diemDi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jT_diemDi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jDateChooser_ngayDi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jL_thoiGianDi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(5, 5, 5)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jL_soHieuMB, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox_soHieuCB, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jL_diemDen, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jT_diemDen, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jL_thoiGianDen, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jDateChooser_ngayDen, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jL_soGhePT, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jT_soGhePT, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jL_giaPT, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jT_giaPT, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jL_soGheTG, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jT_soGheTG, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jL_giaTG, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jT_giaTG, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 16;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 6);
        jPanel1.add(jPanel2, gridBagConstraints);

        jPanel3.setLayout(new java.awt.GridLayout(1, 0));

        jB_them.setText("Thêm");
        jPanel3.add(jB_them);

        jB_sua.setText("Sửa");
        jPanel3.add(jB_sua);

        jB_lamMoi.setText("Làm mới");
        jPanel3.add(jB_lamMoi);

        jB_xoa.setText("Xoá");
        jPanel3.add(jB_xoa);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 16;
        gridBagConstraints.ipadx = 524;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 0, 0, 6);
        jPanel1.add(jPanel3, gridBagConstraints);
        jLabel1.setText("Danh sách chuyến bay");
        jLabel1.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.ipadx = 12;
        gridBagConstraints.ipady = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 45, 6, 0);
        jPanel1.add(jLabel1, gridBagConstraints);

        jL_timKiem.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_timKiem.setText("Tìm kiếm theo : ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.ipadx = 32;
        gridBagConstraints.ipady = 19;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 190, 0, 0);
        jPanel1.add(jL_timKiem, gridBagConstraints);

        jComboBox_tieuChi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Số hiệu chuyến bay", "Số hiệu máy bay", "Điểm đi", "Điểm đến" }));
        jComboBox_tieuChi.setPreferredSize(new java.awt.Dimension(150, 28));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.ipadx = 0;
        gridBagConstraints.ipady = 13;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 0, 0);
        jPanel1.add(jComboBox_tieuChi, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 9;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.ipadx = 135;
        gridBagConstraints.ipady = 13;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 0, 0);
        jPanel1.add(jT_timKiem, gridBagConstraints);

        jL_thongKeVeConLaiTheoNgay.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jL_thongKeVeConLaiTheoNgay.setText("Thống kê vé còn lại theo ngày : ");
        jL_thongKeVeConLaiTheoNgay.setRequestFocusEnabled(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.ipadx = 8;
        gridBagConstraints.ipady = 19;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 168, 0, 0);
        jPanel1.add(jL_thongKeVeConLaiTheoNgay, gridBagConstraints);

        jDateChooser_ngayThongKe.setDateFormatString("EEEE, dd MMM yyyy");
        jDateChooser_ngayThongKe.setPreferredSize(new java.awt.Dimension(135, 28));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 5;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 5;
        gridBagConstraints.ipadx = 50;
        gridBagConstraints.ipady = 13;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 6, 0, 0);
        jPanel1.add(jDateChooser_ngayThongKe, gridBagConstraints);

        jB_xemVeConLai.setText("Xem");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 13;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.ipady = 12;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(5, 6, 0, 0);
        jPanel1.add(jB_xemVeConLai, gridBagConstraints);

        jB_xuatExcel.setText("Xuất Excel");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 15;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 135, 0, 6);
        jPanel1.add(jB_xuatExcel, gridBagConstraints);

        add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jB_dau.setText("|<");
        jB_dau.setMaximumSize(new java.awt.Dimension(23, 23));
        jB_dau.setMinimumSize(new java.awt.Dimension(23, 23));
        jB_dau.setPreferredSize(new java.awt.Dimension(85, 28));
        jPanel_South.add(jB_dau);

        jB_truoc.setText("<");
        jPanel_South.add(jB_truoc);

        jL_trang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jL_trang.setText("Trang 1 / X");
        jPanel_South.add(jL_trang);

        jB_sau.setText(">");
        jPanel_South.add(jB_sau);

        jB_cuoi.setText(">|");
        jB_cuoi.setPreferredSize(new java.awt.Dimension(85, 28));
        jPanel_South.add(jB_cuoi);

        add(jPanel_South, java.awt.BorderLayout.PAGE_END);
    }// </editor-fold>//GEN-END:initComponents

    private void updateTableAndPagination() {
        if (this.quanLy == null) {
            return;
        }
        String tuKhoa = util.SearchText.normalize(jT_timKiem.getText());
        String tieuChi = (String) jComboBox_tieuChi.getSelectedItem();
        List<ChuyenBay> danhSachGoc = this.quanLy.getDanhSachChuyenBay();

        if (tuKhoa.isEmpty()) {
            filteredList = new ArrayList<>(danhSachGoc);
        } else {
            filteredList = danhSachGoc.stream().filter(cb -> {
                if (cb == null) {
                    return false;
                }
                switch (tieuChi) {
                    case "Số hiệu CB":
                        return cb.getSoHieuChuyenBay().toLowerCase().contains(tuKhoa);
                    case "Số hiệu MB":
                        return cb.getSoHieuMayBay().toLowerCase().contains(tuKhoa);
                    case "Điểm đi":
                        return util.SearchText.normalize(cb.getDiemDi()).contains(tuKhoa);
                    case "Điểm đến":
                        return util.SearchText.normalize(cb.getDiemDen()).contains(tuKhoa);
                    case "Hãng":
                        var mb = quanLy.timMayBay(cb.getSoHieuMayBay());
                        var h = mb == null ? null : quanLy.timHang(mb.getMaHang());
                        return h != null && (util.SearchText.normalize(h.getMaHang()+" "+h.getTenHang()+" "+cb.getThoiGianDi().toString().replace('T',' ')).contains(tuKhoa) || util.SearchText.normalize(h.getMaHang()).contains(tuKhoa) || util.SearchText.normalize(h.getTenHang()).contains(tuKhoa));
                    case "Ngày đi (yyyy-MM-dd HH:mm)":
                        return cb.getThoiGianDi().toString().replace('T',' ').contains(tuKhoa);
                    case "Ngày đến (yyyy-MM-dd HH:mm)":
                        return cb.getThoiGianDen().toString().replace('T',' ').contains(tuKhoa);
                    case "Còn ghế theo ngày":
                        return cb.getThoiGianDi().toString().replace('T',' ').contains(tuKhoa) && cb.getSoVeDaBan()<cb.tongSoCho();
                    default:
                        return cb.getSoHieuChuyenBay().toLowerCase().contains(tuKhoa) || cb.getSoHieuMayBay().toLowerCase().contains(tuKhoa) || util.SearchText.normalize(cb.getDiemDi()).contains(tuKhoa) || util.SearchText.normalize(cb.getDiemDen()).contains(tuKhoa);
                }
            }).collect(Collectors.toList());
        }

        int totalItems = filteredList.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / ITEMS_PER_PAGE));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        int startIndex = (currentPage - 1) * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, totalItems);
        List<ChuyenBay> pagedList = filteredList.subList(startIndex, endIndex);

        tableModel.setRowCount(0);
        for (ChuyenBay cb : pagedList) {
            tableModel.addRow(new Object[]{cb.getSoHieuChuyenBay(),
                cb.getSoHieuMayBay(), cb.getDiemDi(),
                cb.getDiemDen(), cb.getThoiGianDi().format(util.DateTimeUtil.TIME_DATE_FORMATTER),
                cb.getThoiGianDen().format(util.DateTimeUtil.TIME_DATE_FORMATTER),
                cb.getSoPhoThong(),
                cb.getSoThuongGia(), cb.getGiaPhoThong(),
                cb.getGiaThuongGia(), cb.getSoVeDaBan(),
                cb.tongSoCho() - cb.getSoVeDaBan()});
        }

        jL_trang.setText("Trang " + currentPage + " / " + totalPages);
        jB_dau.setEnabled(currentPage > 1);
        jB_truoc.setEnabled(currentPage > 1);
        jB_sau.setEnabled(currentPage < totalPages);
        jB_cuoi.setEnabled(currentPage < totalPages);
    }

    @Override
    public void loadDataToTable(QuanLyChung quanLy) {
        this.quanLy = quanLy;
        this.currentPage = 1;
        loadSoHieuMayBay(quanLy);
        if (jT_timKiem != null) {
            jT_timKiem.setText("");
        }
        updateTableAndPagination();
    }

    @Override
    public void fillFieldsFromTable(int viewIndex) {
        int actualIndex = (currentPage - 1) * ITEMS_PER_PAGE + viewIndex;
        if (actualIndex < filteredList.size()) {
            ChuyenBay cb = filteredList.get(actualIndex);
            getjT_soHieuCB().setText(cb.getSoHieuChuyenBay());
            getjComboBox_soHieuMB().setSelectedItem(cb.getSoHieuMayBay());
            getjT_diemDi().setText(cb.getDiemDi());
            getjT_diemDen().setText(cb.getDiemDen());
            getjDateChooser_tgDi().setDate(Date.from(cb.getThoiGianDi().atZone(ZoneId.systemDefault()).toInstant()));
            getjDateChooser_tgDen().setDate(Date.from(cb.getThoiGianDen().atZone(ZoneId.systemDefault()).toInstant()));
            getjT_soGhePT().setText(String.valueOf(cb.getSoPhoThong()));
            getjT_soGheTG().setText(String.valueOf(cb.getSoThuongGia()));
            getjT_giaPT().setText(String.valueOf(cb.getGiaPhoThong()));
            getjT_giaTG().setText(String.valueOf(cb.getGiaThuongGia()));
            getjT_soHieuCB().setEnabled(false);
            getjB_them().setEnabled(false);
            getjB_sua().setEnabled(true);
            getjB_xoa().setEnabled(true);
        }
    }

    public void loadSoHieuMayBay(QuanLyChung quanLy) {
        List<String> soHieuMayBay = quanLy.getDanhSachMayBay().stream().map(MayBay::getSoHieuMayBay).collect(Collectors.toList());
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>(soHieuMayBay.toArray(new String[0]));
        jComboBox_soHieuCB.setModel(model);
    }
    // PHƯƠNG THỨC LẤY DỮ LIỆU TỪ CÁC TRƯỜNG NHẬP LIỆU

    public ChuyenBay getDataFromFields() {
        String soHieuCB = getjT_soHieuCB().getText();
        String soHieuMB = (String) getjComboBox_soHieuMB().getSelectedItem();
        String diemDi = getjT_diemDi().getText();
        String diemDen = getjT_diemDen().getText();
        java.util.Date tgDiDate = getjDateChooser_tgDi().getDate();
        java.util.Date tgDenDate = getjDateChooser_tgDen().getDate();

        if (soHieuCB.isEmpty() || soHieuMB == null || diemDi.isEmpty() || diemDen.isEmpty() || tgDiDate == null || tgDenDate == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ các thông tin bắt buộc.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        LocalDateTime tgDi = tgDiDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime tgDen = tgDenDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();

        if (getjB_them().isEnabled() && tgDi.isBefore(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(this, "Lỗi: Không thể thêm chuyến bay trong quá khứ.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (tgDen.isBefore(tgDi)) {
            JOptionPane.showMessageDialog(this, "Lỗi logic: Thời gian đến không thể trước thời gian đi.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        try {
            int soGhePT = Integer.parseInt(getjT_soGhePT().getText());
            int soGheTG = Integer.parseInt(getjT_soGheTG().getText());
            double giaPT = Double.parseDouble(getjT_giaPT().getText());
            double giaTG = Double.parseDouble(getjT_giaTG().getText());

            if (soGhePT < 0 || soGheTG < 0 || giaPT < 0 || giaTG < 0) {
                JOptionPane.showMessageDialog(this, "Số ghế và giá vé không được là số âm.", "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            return new ChuyenBay(soHieuCB, soHieuMB, diemDi, diemDen, tgDi, tgDen, soGheTG, soGhePT, giaPT, giaTG);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số ghế và giá vé phải là các con số hợp lệ.", "Lỗi định dạng số", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    // PHƯƠNG THỨC XÓA DỮ LIỆU TRÊN CÁC TRƯỜNG NHẬP LIỆU
    public void clearFields() {
        getjT_soHieuCB().setText("");
        getjT_diemDi().setText("");
        getjT_diemDen().setText("");
        getjT_soGhePT().setText("");
        getjT_soGheTG().setText("");
        getjT_giaPT().setText("");
        getjT_giaTG().setText("");
        getjDateChooser_tgDi().setDate(null);
        getjDateChooser_tgDen().setDate(null);
        getjComboBox_soHieuMB().setSelectedIndex(-1);

        getjT_soHieuCB().setEnabled(true);
        getjB_them().setEnabled(true);
        getjB_sua().setEnabled(false);
        getjB_xoa().setEnabled(false);
    }

    private void thietLapChieuRongCot() {
        // Lấy mô hình quản lý cột của bảng
        javax.swing.table.TableColumnModel columnModel = jTable_dsVeMayBay.getColumnModel();

        // Thiết lập chiều rộng mong muốn (setPreferredWidth) cho từng cột
        // (Bạn có thể tùy chỉnh các con số này cho phù hợp)
        columnModel.getColumn(0).setPreferredWidth(100); // Số hiệu CB
        columnModel.getColumn(1).setPreferredWidth(120); // Số hiệu MB
        columnModel.getColumn(2).setPreferredWidth(150); // Điểm đi
        columnModel.getColumn(3).setPreferredWidth(150); // Điểm đến
        columnModel.getColumn(4).setPreferredWidth(180); // TG đi (cần rộng vì có cả ngày và giờ)
        columnModel.getColumn(5).setPreferredWidth(180); // TG đến
        columnModel.getColumn(6).setPreferredWidth(100); // Số ghế PT
        columnModel.getColumn(7).setPreferredWidth(100); // Số ghế TG
        columnModel.getColumn(8).setPreferredWidth(120); // Giá PT
        columnModel.getColumn(9).setPreferredWidth(120); // Giá TG
        columnModel.getColumn(10).setPreferredWidth(100); // Số vé đã bán
        columnModel.getColumn(11).setPreferredWidth(100); // Số vé còn lại
    }

    public JButton getjB_them() {
        return jB_them;
    }

    public JButton getjB_sua() {
        return jB_sua;
    }

    public JButton getjB_xoa() {
        return jB_xoa;
    }

    public JButton getjB_lamMoi() {
        return jB_lamMoi;
    }

    public JTable getjTable_dsChuyenBay() {
        return jTable_dsVeMayBay;
    }

    public JTextField getjT_soHieuCB() {
        return jT_soHieuCB;
    }

    public JTextField getjT_diemDi() {
        return jT_diemDi;
    }

    public JTextField getjT_diemDen() {
        return jT_diemDen;
    }

    public JTextField getjT_soGhePT() {
        return jT_soGhePT;
    }

    public JTextField getjT_soGheTG() {
        return jT_soGheTG;
    }

    public JTextField getjT_giaPT() {
        return jT_giaPT;
    }

    public JTextField getjT_giaTG() {
        return jT_giaTG;
    }

    public JComboBox<String> getjComboBox_soHieuMB() {
        return jComboBox_soHieuCB;
    }

    public com.toedter.calendar.JDateChooser getjDateChooser_tgDi() {
        return jDateChooser_ngayDi;
    }

    public com.toedter.calendar.JDateChooser getjDateChooser_tgDen() {
        return jDateChooser_ngayDen;
    }

    public javax.swing.JButton getjB_xemVeConLai() {
        return jB_xemVeConLai;
    }

    public javax.swing.JButton getjB_xuatExcel() {
        return jB_xuatExcel;
    }

    // Getter này rất quan trọng để lấy danh sách dữ liệu đã được lọc
    public List<ChuyenBay> getFilteredList() {
        return filteredList;
    }

    public com.toedter.calendar.JDateChooser getjDateChooser_ngayThongKe() {
        return jDateChooser_ngayThongKe;
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jB_cuoi;
    private javax.swing.JButton jB_dau;
    private javax.swing.JButton jB_lamMoi;
    private javax.swing.JButton jB_sau;
    private javax.swing.JButton jB_sua;
    private javax.swing.JButton jB_them;
    private javax.swing.JButton jB_truoc;
    private javax.swing.JButton jB_xemVeConLai;
    private javax.swing.JButton jB_xoa;
    private javax.swing.JButton jB_xuatExcel;
    private javax.swing.JComboBox<String> jComboBox_soHieuCB;
    private javax.swing.JComboBox<String> jComboBox_tieuChi;
    private com.toedter.calendar.JDateChooser jDateChooser_ngayDen;
    private com.toedter.calendar.JDateChooser jDateChooser_ngayDi;
    private com.toedter.calendar.JDateChooser jDateChooser_ngayThongKe;
    private javax.swing.JLabel jL_diemDen;
    private javax.swing.JLabel jL_diemDi;
    private javax.swing.JLabel jL_giaPT;
    private javax.swing.JLabel jL_giaTG;
    private javax.swing.JLabel jL_soGhePT;
    private javax.swing.JLabel jL_soGheTG;
    private javax.swing.JLabel jL_soHieuCB;
    private javax.swing.JLabel jL_soHieuMB;
    private javax.swing.JLabel jL_thoiGianDen;
    private javax.swing.JLabel jL_thoiGianDi;
    private javax.swing.JLabel jL_thongKeVeConLaiTheoNgay;
    private javax.swing.JLabel jL_timKiem;
    private javax.swing.JLabel jL_trang;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel_South;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTextField jT_diemDen;
    private javax.swing.JTextField jT_diemDi;
    private javax.swing.JTextField jT_giaPT;
    private javax.swing.JTextField jT_giaTG;
    private javax.swing.JTextField jT_soGhePT;
    private javax.swing.JTextField jT_soGheTG;
    private javax.swing.JTextField jT_soHieuCB;
    private javax.swing.JTextField jT_timKiem;
    private javax.swing.JTable jTable_dsVeMayBay;
    // End of variables declaration//GEN-END:variables

    class PastFlightRenderer extends javax.swing.table.DefaultTableCellRenderer {

        @Override
        public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            // Lấy component cha (ô cell)
            java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            c.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());

            // Tính toán chỉ số thực tế trong danh sách đã lọc
            int modelRow = (currentPage - 1) * ITEMS_PER_PAGE + table.convertRowIndexToModel(row);

            // Lấy đối tượng ChuyenBay tương ứng
            if (modelRow < filteredList.size()) {
                ChuyenBay cb = filteredList.get(modelRow);

                // Kiểm tra nếu chuyến bay đã cất cánh
                if (!cb.getThoiGianDi().isAfter(java.time.LocalDateTime.now())) {
                    // Nếu đã chọn dòng thì nền màu xanh, chữ trắng
                    if (isSelected) {
                        c.setBackground(table.getSelectionBackground());
                        c.setForeground(table.getSelectionForeground());
                    } else {
                        // Nếu không, nền màu đỏ nhạt, chữ xám đậm
                        c.setBackground(util.UITheme.isDark() ? new java.awt.Color(82, 45, 45) : new java.awt.Color(255, 230, 230)); // Màu đỏ nhạt
                        c.setForeground(util.UITheme.isDark() ? new java.awt.Color(255, 220, 220) : new java.awt.Color(102, 55, 55)); // Màu xám
                    }
                } else {
                    // Nếu là chuyến bay trong tương lai, trả về màu mặc định
                    if (isSelected) {
                        c.setBackground(table.getSelectionBackground());
                        c.setForeground(table.getSelectionForeground());
                    } else {
                        c.setBackground(table.getBackground());
                        c.setForeground(table.getForeground());
                    }
                }
            }
            return c;
        }
    }
}
