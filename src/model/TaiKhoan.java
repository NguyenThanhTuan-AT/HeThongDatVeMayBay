package model;

import java.util.*;
import util.FileIOUtil;
import util.PasswordHash;

public class TaiKhoan {

    public enum LoaiTaiKhoan {
        ADMIN,
        USER
    }

    private String tenDangNhap;
    private String matKhau;
    private LoaiTaiKhoan loaiTaiKhoan;
    private String hoTen;
    private String cccd;
    private String email;
    private String soDienThoai;
    private String ngaySinh; // ISO yyyy-MM-dd, compatible with existing JSON

    public String getEmail() { return email; }
    public String getSoDienThoai() { return soDienThoai; }
    public java.time.LocalDate getNgaySinh() { return ngaySinh == null ? null : java.time.LocalDate.parse(ngaySinh); }
    public void capNhatHoSo(String email, String phone, java.time.LocalDate birth) {
        if (email == null || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Email không hợp lệ.");
        if (phone == null || !phone.matches("(?:\\+84|0)[0-9]{9}")) throw new IllegalArgumentException("SĐT không hợp lệ (0 hoặc +84, tiếp theo 9 số).");
        if (birth == null || birth.isAfter(java.time.LocalDate.now()) || birth.isBefore(java.time.LocalDate.now().minusYears(120))) throw new IllegalArgumentException("Ngày sinh không hợp lệ.");
        this.email = email; this.soDienThoai = phone; this.ngaySinh = birth.toString();
    }

    public TaiKhoan() {
    }

    public TaiKhoan(String tenDangNhap, String matKhau, LoaiTaiKhoan loaiTaiKhoan) {
//Chưa cần thiết
//        if (matKhau == null || matKhau.length() < 6) {
//            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự");
//        }
        this.tenDangNhap = tenDangNhap;
        this.matKhau = PasswordHash.encode(matKhau);
        this.loaiTaiKhoan = loaiTaiKhoan;
    }

    public TaiKhoan(String tenDangNhap, String matKhau, LoaiTaiKhoan loaiTaiKhoan, String hoTen, String cccd) {
        this.tenDangNhap = tenDangNhap;
        this.matKhau = PasswordHash.encode(matKhau);
        this.loaiTaiKhoan = loaiTaiKhoan;
        this.hoTen = hoTen;
        this.cccd = cccd;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getCccd() {
        return cccd;
    }

    public void setCccd(String cccd) {
        this.cccd = cccd;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    // Chỉ dùng nội bộ, tuyệt đối không hiển thị hoặc xuất Excel.
    String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
//        Chưa cần thiết
//        if (matKhau == null || matKhau.length() < 6) {
//            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự");
//        }
        this.matKhau = PasswordHash.encode(matKhau);
    }

    public LoaiTaiKhoan getLoaiTaiKhoan() {
        return loaiTaiKhoan;
    }

    public void setLoaiTaiKhoan(LoaiTaiKhoan loaiTaiKhoan) {
        this.loaiTaiKhoan = loaiTaiKhoan;
    }

    public boolean migratePassword() {
        if (PasswordHash.isEncoded(matKhau)) return false;
        matKhau = PasswordHash.encode(matKhau); return true;
    }

    public boolean laAdmin() {
        return loaiTaiKhoan == LoaiTaiKhoan.ADMIN;
    }

    public boolean kiemTraMatKhau(String matKhauNhapVao) {
        return PasswordHash.verify(matKhauNhapVao, this.matKhau);
    }

    public void doiMatKhau(String matKhauMoi) {
        setMatKhau(matKhauMoi);
    }

    // Bản sao nội bộ, không băm lại mật khẩu đã mã hóa.
    public TaiKhoan banSao() { TaiKhoan copy = new TaiKhoan(); copy.tenDangNhap = tenDangNhap; copy.khoiPhuc(this); return copy; }
    void khoiPhuc(TaiKhoan old) {
        matKhau = old.matKhau; loaiTaiKhoan = old.loaiTaiKhoan; hoTen = old.hoTen; cccd = old.cccd;
        email = old.email; soDienThoai = old.soDienThoai; ngaySinh = old.ngaySinh;
    }

    public void capNhatThongTin(TaiKhoan moi) {
        this.matKhau = moi.getMatKhau();
        this.loaiTaiKhoan = moi.getLoaiTaiKhoan();
        this.hoTen = moi.getHoTen();
        this.cccd = moi.getCccd();
        if (moi.email != null) this.email = moi.email;
        if (moi.soDienThoai != null) this.soDienThoai = moi.soDienThoai;
        if (moi.ngaySinh != null) this.ngaySinh = moi.ngaySinh;
    }

    @Override
    public String toString() {
        return "TaiKhoan{"
                + "tenDangNhap='" + tenDangNhap + '\''
                + ", loaiTaiKhoan=" + loaiTaiKhoan
                + '}';
    }

    public static List<TaiKhoan> docTuFile(String tenFile) {
        return FileIOUtil.docTuFile(tenFile, TaiKhoan.class);
    }

    public static void ghiVaoFile(String tenFile, List<TaiKhoan> danhSach) {
        FileIOUtil.ghiVaoFile(tenFile, danhSach);
    }
}
