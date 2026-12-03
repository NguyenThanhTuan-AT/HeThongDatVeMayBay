package view;

import javax.swing.JOptionPane;
import model.HanhKhach;
import model.QuanLyChung;
import model.TaiKhoan;

public class ThayDoiThongTinFrame extends javax.swing.JFrame {

    private QuanLyChung quanLy;
    private TaiKhoan taiKhoanHienTai;
    private java.awt.Frame parent;
    private final javax.swing.JTextField emailField = new javax.swing.JTextField(24);
    private final javax.swing.JTextField phoneField = new javax.swing.JTextField(24);
    private final javax.swing.JTextField birthField = new javax.swing.JTextField(24);
    private void showProfileFields() {
        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(20,20,20,20));
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints(); c.insets = new java.awt.Insets(5,5,5,5); c.anchor = java.awt.GridBagConstraints.WEST;
        c.gridx=0; c.gridy=0; c.gridwidth=2; form.add(jLabel2,c); c.gridwidth=1;
        Object[][] rows = {{"Tên đăng nhập",jT_tenDangNhap},{"Họ tên",jT_hoTen},{"CCCD",jT_CCCD},{"Email",emailField},{"Số điện thoại",phoneField},{"Ngày sinh (yyyy-MM-dd)",birthField}};
        for (Object[] row : rows) { c.gridy++; c.gridx=0; c.weightx=0; c.fill=java.awt.GridBagConstraints.NONE; form.add(new javax.swing.JLabel((String)row[0]),c); c.gridx=1; c.weightx=1; c.fill=java.awt.GridBagConstraints.HORIZONTAL; form.add((javax.swing.JComponent)row[1],c); }
        c.gridy++; c.gridx=0; c.gridwidth=2; javax.swing.JPanel buttons=new javax.swing.JPanel(); buttons.add(jButton_capNhat); buttons.add(jButton_huy); form.add(buttons,c);
        setContentPane(form); pack();
    }

    public ThayDoiThongTinFrame(QuanLyChung quanLy, TaiKhoan taiKhoan, java.awt.Frame parent) {
        this.quanLy = quanLy;
        this.parent = parent;
        this.taiKhoanHienTai = taiKhoan;
        initComponents();
        jLabel2.setFont(util.UITheme.title());
        this.setTitle("Thay đổi Thông tin cá nhân");

        // 3. Điền thông tin hiện tại của người dùng vào các ô
        jT_tenDangNhap.setText(taiKhoan.getTenDangNhap());
        jT_hoTen.setText(taiKhoan.getHoTen());
        jT_CCCD.setText(taiKhoan.getCccd());

        // Không cho phép sửa Tên đăng nhập và CCCD (khóa chính)
        jT_tenDangNhap.setEditable(false);
        jT_CCCD.setEditable(false);

        jT_hoTen.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jT_CCCD.requestFocusInWindow();
            }
        });
        jT_CCCD.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton_capNhatActionPerformed(evt);
            }
        });
        jButton_capNhat.addActionListener(this::jButton_capNhatActionPerformed);
        jButton_huy.addActionListener(this::jButton_huyActionPerformed);
        emailField.setText(taiKhoan.getEmail()); phoneField.setText(taiKhoan.getSoDienThoai());
        birthField.setText(taiKhoan.getNgaySinh()==null ? "" : taiKhoan.getNgaySinh().toString());
        showProfileFields(); getRootPane().setDefaultButton(jButton_capNhat);
        this.setLocationRelativeTo(parent);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jT_tenDangNhap = new javax.swing.JTextField();
        jL_hoTen = new javax.swing.JLabel();
        jT_hoTen = new javax.swing.JTextField();
        jL_CCCD = new javax.swing.JLabel();
        jT_CCCD = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jButton_capNhat = new javax.swing.JButton();
        jButton_huy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLabel1.setText("Tên đăng nhập");

        jT_tenDangNhap.setEditable(false);

        jL_hoTen.setText("Họ tên");

        jL_CCCD.setText("CCCD");
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Thay đổi thông tin");

        jButton_capNhat.setText("Cập nhật");

        jButton_huy.setText("Huỷ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGroup(layout.createSequentialGroup()
                .addGap(61, 61, 61)
                .addComponent(jLabel1)
                .addGap(6, 6, 6)
                .addComponent(jT_tenDangNhap, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(81, 81, 81)
                .addComponent(jButton_capNhat, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(51, 51, 51)
                .addComponent(jButton_huy, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addGap(61, 61, 61)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jL_CCCD, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jT_CCCD, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jL_hoTen, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(jT_hoTen, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jT_tenDangNhap, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jL_hoTen, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jT_hoTen, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jT_CCCD, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jL_CCCD, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton_capNhat, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton_huy, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton_huyActionPerformed(java.awt.event.ActionEvent evt) {
        this.dispose();
    }

    private void jButton_capNhatActionPerformed(java.awt.event.ActionEvent evt) {
        String hoTenMoi = jT_hoTen.getText().trim();
        if (hoTenMoi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ tên không được để trống.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String date = birthField.getText().trim();
            quanLy.capNhatHoSo(taiKhoanHienTai.getTenDangNhap(), hoTenMoi,emailField.getText().trim(),phoneField.getText().trim(),date.isEmpty()?null:java.time.LocalDate.parse(date));
            if (parent instanceof Frame_User f) f.refreshGreeting();
            if (parent instanceof Frame_Admin f) f.refreshGreeting();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể cập nhật", JOptionPane.ERROR_MESSAGE); return;
        }
        JOptionPane.showMessageDialog(this, "Cập nhật thông tin thành công!");
        this.dispose();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton_capNhat;
    private javax.swing.JButton jButton_huy;
    private javax.swing.JLabel jL_CCCD;
    private javax.swing.JLabel jL_hoTen;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JTextField jT_CCCD;
    private javax.swing.JTextField jT_hoTen;
    private javax.swing.JTextField jT_tenDangNhap;
    // End of variables declaration//GEN-END:variables
}
