package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import util.FileIOUtil;

public class QuanLyChung {

    private Map<String, ChuyenBay> mapChuyenBay;
    private Map<String, VeMayBay> mapVe;
    private Map<String, HanhKhach> mapHanhKhach;
    private Map<String, HangHangKhong> mapHang;
    private Map<String, MayBay> mapMayBay;
    private Map<String, TaiKhoan> mapTaiKhoan;

    private int lastVeId;

    public QuanLyChung() {
        boolean newData = !FileIOUtil.hasSnapshot() && !FileIOUtil.hasLegacy();
        // Đọc dữ liệu từ các file
        List<ChuyenBay> listChuyenBay = FileIOUtil.docTuFile("chuyenbay.json", ChuyenBay.class);
        List<VeMayBay> listVe = FileIOUtil.docTuFile("ve.json", VeMayBay.class);
        List<HanhKhach> listHanhKhach = FileIOUtil.docTuFile("hanhkhach.json", HanhKhach.class);
        List<HangHangKhong> listHang = FileIOUtil.docTuFile("hang.json", HangHangKhong.class);
        List<MayBay> listMayBay = FileIOUtil.docTuFile("maybay.json", MayBay.class);
        List<TaiKhoan> listTaiKhoan = FileIOUtil.docTuFile("taikhoan.json", TaiKhoan.class);

        // Chuyển từ List sang Map để tối ưu tốc độ truy vấn
        mapChuyenBay = listChuyenBay.stream().collect(Collectors.toMap(ChuyenBay::getSoHieuChuyenBay, cb -> cb, (oldValue, newValue) -> oldValue, TreeMap::new));
        mapVe = listVe.stream().collect(Collectors.toMap(VeMayBay::getMaVe, ve -> ve, (oldValue, newValue) -> oldValue, TreeMap::new));
        mapHanhKhach = listHanhKhach.stream().collect(Collectors.toMap(HanhKhach::getCccd, hk -> hk, (oldValue, newValue) -> oldValue, TreeMap::new));
        mapHang = listHang.stream().collect(Collectors.toMap(HangHangKhong::getMaHang, hhk -> hhk, (oldValue, newValue) -> oldValue, TreeMap::new));
        mapMayBay = listMayBay.stream().collect(Collectors.toMap(MayBay::getSoHieuMayBay, mb -> mb, (oldValue, newValue) -> oldValue, TreeMap::new));
        mapTaiKhoan = listTaiKhoan.stream().collect(Collectors.toMap(TaiKhoan::getTenDangNhap, tk -> tk, (oldValue, newValue) -> oldValue, TreeMap::new));

        // Khởi tạo lastVeId để tạo mã vé không trùng lặp
        this.lastVeId = mapVe.keySet().stream()
                .filter(maVe -> maVe.matches("VE[0-9]{1,9}"))
                .mapToInt(maVe -> Integer.parseInt(maVe.substring(2)))
                .max()
                .orElse(0);

        if (newData) { createDemo(); }
        dongBoDuLieu();
        boolean migrated = false;
        for (TaiKhoan tk : mapTaiKhoan.values()) migrated |= tk.migratePassword();
        if (newData || !FileIOUtil.hasSnapshot() || migrated) luuToanBoDuLieuVaoFile();
    }

    private void createDemo() {
        var now = LocalDate.now().plusDays(1).atTime(9,0);
        var h = new HangHangKhong("FD", "FlightDesk Demo");
        mapHang.put(h.getMaHang(), h);
        var m = new MayBay("FD-A01", "FD");
        mapMayBay.put(m.getSoHieuMayBay(),m);
        var f1 = new ChuyenBay("FD101", "FD-A01", "Hà Nội", "TP. Hồ Chí Minh", now, now.plusHours(2), 12, 120, 1500000, 3400000);
        var f2 = new ChuyenBay("FD102", "FD-A01", "TP. Hồ Chí Minh", "Hà Nội", now.plusHours(4), now.plusHours(6), 12, 120, 1600000, 3500000);
        var f3 = new ChuyenBay("FD103", "FD-A01", "Hà Nội", "Đà Nẵng", now.plusDays(1), now.plusDays(1).plusHours(1), 12, 120, 1100000, 2500000);
        for (var f : List.of(f1,f2,f3)) mapChuyenBay.put(f.getSoHieuChuyenBay(),f);
        var admin = new TaiKhoan("admin", "DemoAdmin2026!", TaiKhoan.LoaiTaiKhoan.ADMIN, "Quản trị demo", null);
        var user = new TaiKhoan("demo", "DemoUser2026!", TaiKhoan.LoaiTaiKhoan.USER, "Hành khách demo", "000000000001");
        mapTaiKhoan.put(admin.getTenDangNhap(),admin); mapTaiKhoan.put(user.getTenDangNhap(),user);
        mapHanhKhach.put(user.getCccd(),new HanhKhach(user.getCccd(),user.getHoTen()));
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
    private void validateFlight(ChuyenBay f) {
        require(f != null && f.getSoHieuChuyenBay() != null && !f.getSoHieuChuyenBay().isBlank(), "Thiếu mã chuyến bay.");
        require(timMayBay(f.getSoHieuMayBay()) != null, "Máy bay không tồn tại.");
        require(f.getDiemDi()!=null && f.getDiemDen()!=null && !f.getDiemDi().isBlank() && !f.getDiemDen().isBlank() && !f.getDiemDi().equalsIgnoreCase(f.getDiemDen()), "Điểm đi và đến phải khác nhau.");
        require(f.getThoiGianDi()!=null && f.getThoiGianDen()!=null && f.getThoiGianDen().isAfter(f.getThoiGianDi()), "Thời gian đến phải sau thời gian đi.");
        require(mapChuyenBay.values().stream().noneMatch(old ->
                !Objects.equals(old.getSoHieuChuyenBay(), f.getSoHieuChuyenBay()) &&
                Objects.equals(old.getSoHieuMayBay(), f.getSoHieuMayBay()) &&
                (old.getThoiGianDi()==null || old.getThoiGianDen()==null || !old.getThoiGianDen().isAfter(old.getThoiGianDi()) || (old.getThoiGianDi().isBefore(f.getThoiGianDen()) && f.getThoiGianDi().isBefore(old.getThoiGianDen())))), "Máy bay đã có chuyến bay trùng thời gian.");
        require(f.getSoPhoThong()>=0 && f.getSoThuongGia()>=0 && f.tongSoCho()>0, "Số ghế không hợp lệ.");
        require(Double.isFinite(f.getGiaPhoThong()) && f.getGiaPhoThong()>=0 && Double.isFinite(f.getGiaThuongGia()) && f.getGiaThuongGia()>=0, "Giá vé không hợp lệ.");
    }
    public double giaVe(VeMayBay ve) {
        if (ve.getGiaDaMua()!=null) return ve.getGiaDaMua();
        ChuyenBay cb = timChuyenBay(ve.getSoHieuChuyenBay());
        return cb == null ? 0 : ve.laThuongGia() ? cb.getGiaThuongGia() : cb.getGiaPhoThong();
    }

    private void dongBoDuLieu() {
        mapChuyenBay.values().forEach(ChuyenBay::resetLinks);
        mapHang.values().forEach(HangHangKhong::resetLinks);
        mapHanhKhach.values().forEach(h -> h.setDanhSachMaVe(new ArrayList<>()));
        for (VeMayBay ve : mapVe.values()) {
            ChuyenBay cb = mapChuyenBay.get(ve.getSoHieuChuyenBay());
            if (cb != null) {
                if (ve.getGiaDaMua()==null) ve.setGiaDaMua(giaVe(ve));
                cb.themVe(ve);
            }
            HanhKhach hk = mapHanhKhach.get(ve.getCccdHanhKhach());
            if (hk != null) {
                hk.themMaVe(ve.getMaVe());
            }
        }

        for (MayBay mb : mapMayBay.values()) {
            HangHangKhong hhk = mapHang.get(mb.getMaHang());
            if (hhk != null) {
                hhk.themMayBay(mb);
            }
        }

        for (ChuyenBay cb : mapChuyenBay.values()) {
            MayBay mb = timMayBay(cb.getSoHieuMayBay());
            if (mb != null) {
                HangHangKhong hhk = mapHang.get(mb.getMaHang());
                if (hhk != null) {
                    hhk.themChuyenBay(cb);
                }
            }
        }
    }

    // Snapshot RAM trước CRUD; lồng các thao tác liên quan thành một lần ghi.
    private boolean inTransaction;
    private <T> Runnable backup(Map<String,T> map, java.util.function.Function<T,T> copy,
            java.util.function.BiConsumer<T,T> restore) {
        Map<String,T> originals = new TreeMap<>(map);
        Map<String,T> values = new TreeMap<>();
        originals.forEach((k,v) -> values.put(k,copy.apply(v)));
        return () -> { map.clear(); map.putAll(originals); originals.forEach((k,v) -> restore.accept(v,values.get(k))); };
    }
    private void transaction(Runnable action) {
        if (inTransaction) { action.run(); return; }
        List<Runnable> undo = List.of(
            backup(mapChuyenBay, f -> new ChuyenBay(f.getSoHieuChuyenBay(),f.getSoHieuMayBay(),f.getDiemDi(),f.getDiemDen(),f.getThoiGianDi(),f.getThoiGianDen(),f.getSoThuongGia(),f.getSoPhoThong(),f.getGiaPhoThong(),f.getGiaThuongGia()), ChuyenBay::capNhatThongTin),
            backup(mapVe, VeMayBay::banSao, VeMayBay::khoiPhuc),
            backup(mapHanhKhach, h -> new HanhKhach(h.getCccd(),h.getHoTen()), (h,old) -> h.setHoTen(old.getHoTen())),
            backup(mapHang, h -> new HangHangKhong(h.getMaHang(),h.getTenHang()), HangHangKhong::capNhatThongTin),
            backup(mapMayBay, m -> new MayBay(m.getSoHieuMayBay(),m.getMaHang()), MayBay::capNhatThongTin),
            backup(mapTaiKhoan, TaiKhoan::banSao, TaiKhoan::khoiPhuc));
        int oldId = lastVeId;
        inTransaction = true;
        try { action.run(); dongBoDuLieu(); luuToanBoDuLieuVaoFile(); }
        catch (RuntimeException ex) { undo.forEach(Runnable::run); lastVeId = oldId; dongBoDuLieu(); throw ex; }
        finally { inTransaction = false; }
    }

    // =============== QUẢN LÝ CHUYẾN BAY ===============
    public synchronized void themChuyenBay(ChuyenBay cb) {
        transaction(() -> {
            validateFlight(cb);
            require(!mapChuyenBay.containsKey(cb.getSoHieuChuyenBay()), "Mã chuyến bay đã tồn tại.");
            mapChuyenBay.put(cb.getSoHieuChuyenBay(), cb);
            dongBoDuLieu();
        });
    }

    public synchronized void suaChuyenBay(ChuyenBay cbMoi) {
        transaction(() -> {
            ChuyenBay cbCu = timChuyenBay(cbMoi.getSoHieuChuyenBay());
            if (cbCu != null) {
                validateFlight(cbMoi);
                require(cbMoi.getSoPhoThong() >= cbCu.getSoVeDaBanPhoThong() && cbMoi.getSoThuongGia() >= cbCu.getSoVeDaBanThuongGia(), "Không thể giảm số ghế dưới số vé đã bán.");
                cbCu.capNhatThongTin(cbMoi);
                dongBoDuLieu();
            }
        });
    }

    public synchronized void xoaChuyenBay(String soHieu) {
        transaction(() -> {
            ChuyenBay cb = timChuyenBay(soHieu);
            if (cb != null) {
                List<VeMayBay> veLienQuan = new ArrayList<>(cb.getDanhSachVe());
                for (VeMayBay ve : veLienQuan) {
                    xoaVe(ve.getMaVe());
                }

                mapChuyenBay.remove(soHieu);
                dongBoDuLieu();
            }
        });
    }

    public ChuyenBay timChuyenBay(String soHieu) {
        return soHieu == null ? null : mapChuyenBay.get(soHieu);
    }

    public List<ChuyenBay> locChuyenBayTheoNgay(LocalDate ngay) {
        return mapChuyenBay.values().stream()
                .filter(cb -> cb.getThoiGianDi() != null && cb.getThoiGianDi().toLocalDate().equals(ngay))
                .collect(Collectors.toList());
    }

    public List<ChuyenBay> locChuyenBayTheoHang(String maHang) {
        if (maHang == null) return List.of();
        return mapChuyenBay.values().stream()
                .filter(cb -> {
                    MayBay mb = timMayBay(cb.getSoHieuMayBay());
                    return mb != null && Objects.equals(maHang,mb.getMaHang());
                })
                .collect(Collectors.toList());
    }

    public List<ChuyenBay> locChuyenBayConTrongTheoNgay(LocalDate ngay) {
        return mapChuyenBay.values().stream()
                .filter(cb -> cb.getThoiGianDi() != null
                && cb.getThoiGianDi().toLocalDate().equals(ngay)
                && cb.getSoVeDaBan() < (cb.getSoPhoThong() + cb.getSoThuongGia()))
                .collect(Collectors.toList());
    }

    public List<ChuyenBay> locChuyenBayConTrongTheoKhoangGio(LocalDate ngay, int gioBatDau, int gioKetThuc) {
        return mapChuyenBay.values().stream()
                .filter(cb -> {
                    LocalDateTime tgDi = cb.getThoiGianDi();
                    return tgDi != null
                            && tgDi.toLocalDate().equals(ngay)
                            && tgDi.getHour() >= gioBatDau
                            && tgDi.getHour() <= gioKetThuc
                            && cb.getSoVeDaBan() < (cb.getSoPhoThong() + cb.getSoThuongGia());
                })
                .collect(Collectors.toList());
    }

    // ================= QUẢN LÝ VÉ ================
    private String taoMaVeMoi() {
        String id;
        do { id = String.format(Locale.ROOT, "VE%03d", ++lastVeId); } while (mapVe.containsKey(id));
        return id;
    }

    public synchronized VeMayBay datVe(String cccd, String soHieu, VeMayBay.HangVe hangVe) {
        HanhKhach hk = timHanhKhach(cccd);
        require(hk != null, "Hành khách không tồn tại.");
        return datNhieuVe(cccd, soHieu, hangVe, List.of(new HanhKhach(cccd, hk.getHoTen()))).get(0);
    }

    /** All-or-nothing group booking; one passenger per ticket, same cabin. */
    public synchronized List<VeMayBay> datNhieuVe(String owner, String soHieu, VeMayBay.HangVe hangVe, List<HanhKhach> passengers) {
        ChuyenBay cb = timChuyenBay(soHieu);
        require(timHanhKhach(owner) != null, "Người đặt không tồn tại.");
        require(cb != null && cb.getThoiGianDi()!=null && cb.getThoiGianDi().isAfter(LocalDateTime.now()), "Chuyến bay không tồn tại hoặc đã khởi hành.");
        require(passengers != null && !passengers.isEmpty() && passengers.size() <= 9 && hangVe != null, "Chọn từ 1 đến 9 hành khách và hạng vé.");
        int remaining = hangVe == VeMayBay.HangVe.PHO_THONG ? cb.getSoPhoThong()-cb.getSoVeDaBanPhoThong() : cb.getSoThuongGia()-cb.getSoVeDaBanThuongGia();
        require(remaining >= passengers.size(), "Không đủ ghế trong hạng vé đã chọn.");
        Set<String> seen = new HashSet<>();
        for (HanhKhach p : passengers) {
            require(p != null && p.getCccd() != null && p.getCccd().matches("[0-9]{12}") && p.getHoTen() != null && !p.getHoTen().isBlank(), "Mỗi hành khách cần họ tên và CCCD 12 số.");
            require(seen.add(p.getCccd()), "CCCD hành khách bị trùng.");
            HanhKhach old = timHanhKhach(p.getCccd());
            require(old == null || util.SearchText.normalize(old.getHoTen()).equals(util.SearchText.normalize(p.getHoTen())), "Họ tên không khớp CCCD đã có trong hệ thống.");
            require(mapVe.values().stream().noneMatch(v -> Objects.equals(v.getSoHieuChuyenBay(),soHieu) && Objects.equals(v.getCccdHanhKhach(),p.getCccd())), "Hành khách đã có vé trên chuyến bay này.");
        }
        List<String> newPassengers = new ArrayList<>(); List<VeMayBay> booked = new ArrayList<>();
        int previousId = lastVeId;
        try {
            for (HanhKhach p : passengers) {
                if (timHanhKhach(p.getCccd()) == null) { mapHanhKhach.put(p.getCccd(), new HanhKhach(p.getCccd(),p.getHoTen().trim())); newPassengers.add(p.getCccd()); }
                VeMayBay v = new VeMayBay(taoMaVeMoi(),soHieu,hangVe,p.getCccd());
                v.setCccdNguoiDat(owner); v.setGiaDaMua(giaVe(v)); mapVe.put(v.getMaVe(),v); booked.add(v);
            }
            dongBoDuLieu(); luuToanBoDuLieuVaoFile(); return List.copyOf(booked);
        } catch (RuntimeException ex) {
            booked.forEach(v -> mapVe.remove(v.getMaVe())); newPassengers.forEach(mapHanhKhach::remove); lastVeId = previousId; dongBoDuLieu(); throw ex;
        }
    }
    public boolean coQuyenXemVe(String owner, VeMayBay v) { return owner != null && v != null && Objects.equals(owner, v.getCccdNguoiDat()); }
    public List<VeMayBay> timVeCuaNguoiDat(String owner) { return mapVe.values().stream().filter(v -> coQuyenXemVe(owner,v)).toList(); }
    public synchronized void huyVeCuaNguoiDat(String owner, String maVe) {
        VeMayBay v = timVe(maVe); require(coQuyenXemVe(owner,v), "Bạn không có quyền hủy vé này.");
        ChuyenBay cb = timChuyenBay(v.getSoHieuChuyenBay());
        require(cb != null && cb.getThoiGianDi()!=null && cb.getThoiGianDi().isAfter(LocalDateTime.now()), "Không thể hủy vé sau khi chuyến bay khởi hành.");
        xoaVe(maVe);

    }
    public String maHangCuaChuyenBay(ChuyenBay cb) {
        MayBay mb = cb == null ? null : timMayBay(cb.getSoHieuMayBay());
        return mb == null ? "Không rõ" : mb.getMaHang();
    }
    public String tenHangCuaChuyenBay(ChuyenBay cb) {
        HangHangKhong h = timHang(maHangCuaChuyenBay(cb)); return h == null ? "Không rõ" : h.getTenHang();
    }
    public synchronized void capNhatHoTen(String username, String name) {
        TaiKhoan tk = timTaiKhoan(username); require(tk != null && name != null && !name.isBlank(), "Họ tên không được để trống.");
        HanhKhach hk = timHanhKhach(tk.getCccd()); String old = tk.getHoTen(), oldHk = hk == null ? null : hk.getHoTen();
        tk.setHoTen(name.trim()); if (hk != null) hk.setHoTen(name.trim());
        try { luuToanBoDuLieuVaoFile(); } catch(RuntimeException ex) { tk.setHoTen(old); if (hk != null) hk.setHoTen(oldHk); throw ex; }
    }

    public synchronized void capNhatHoSo(String username, String name, String email, String phone, LocalDate birth) {
        transaction(() -> {
            TaiKhoan tk = timTaiKhoan(username);
            require(tk != null && name != null && !name.isBlank(), "Họ tên không được để trống.");
            if (!(util.SearchText.normalize(email).isEmpty() && util.SearchText.normalize(phone).isEmpty() && birth == null && tk.getEmail()==null && tk.getSoDienThoai()==null && tk.getNgaySinh()==null)) tk.capNhatHoSo(email,phone,birth);
            tk.setHoTen(name.trim()); HanhKhach hk = timHanhKhach(tk.getCccd()); if (hk != null) hk.setHoTen(name.trim());
        });
    }
    public synchronized void doiMatKhau(String username, String oldPassword, String newPassword) {
        transaction(() -> {
            TaiKhoan tk = timTaiKhoan(username);
            require(tk != null && tk.kiemTraMatKhau(oldPassword), "Mật khẩu hiện tại không đúng.");
            require(newPassword != null && newPassword.length() >= 8, "Mật khẩu mới phải có ít nhất 8 ký tự.");
            tk.setMatKhau(newPassword);
        });
    }

    public synchronized void themVe(VeMayBay ve, HanhKhach hk) {
        transaction(() -> {
            require(ve != null && hk != null && ve.getMaVe()!=null && !ve.getMaVe().isBlank() && !mapVe.containsKey(ve.getMaVe()), "Vé hoặc hành khách không hợp lệ, hoặc mã vé trùng.");
            ChuyenBay cb = timChuyenBay(ve.getSoHieuChuyenBay());
            require(cb != null && cb.getThoiGianDi()!=null && cb.getThoiGianDi().isAfter(LocalDateTime.now()) && ve.getHangVe()!=null && cb.conChoTrong(ve.getHangVe()), "Chuyến bay không còn chỗ hoặc đã khởi hành.");
            require(timHanhKhach(hk.getCccd()) != null, "Hành khách không tồn tại.");
            require(mapVe.values().stream().noneMatch(v -> Objects.equals(v.getSoHieuChuyenBay(),ve.getSoHieuChuyenBay()) && Objects.equals(v.getCccdHanhKhach(),hk.getCccd())), "Hành khách đã có vé trên chuyến bay này.");
            ve.setCccdHanhKhach(hk.getCccd());
            if (ve.getGiaDaMua()==null) ve.setGiaDaMua(giaVe(ve));
            mapVe.put(ve.getMaVe(), ve); dongBoDuLieu();
        });
    }

    public synchronized void suaVe(VeMayBay veMoi) {
        transaction(() -> {
            VeMayBay cu = timVe(veMoi.getMaVe());
            require(cu != null, "Không tìm thấy vé.");
            ChuyenBay cb = timChuyenBay(veMoi.getSoHieuChuyenBay());
            require(cb != null && veMoi.getHangVe()!=null, "Chuyến bay hoặc hạng vé không hợp lệ.");
            require(mapVe.values().stream().noneMatch(v -> v != cu && Objects.equals(v.getSoHieuChuyenBay(),veMoi.getSoHieuChuyenBay()) && Objects.equals(v.getCccdHanhKhach(),cu.getCccdHanhKhach())), "Hành khách đã có vé trên chuyến bay này.");
            boolean changed = !cu.getSoHieuChuyenBay().equals(veMoi.getSoHieuChuyenBay()) || cu.getHangVe()!=veMoi.getHangVe();
            if(changed) require(cb.getThoiGianDi().isAfter(LocalDateTime.now()) && cb.conChoTrong(veMoi.getHangVe()), "Chuyến bay mới đã khởi hành hoặc hạng vé hết chỗ.");
            cu.capNhatThongTin(veMoi);
            if(veMoi.getGiaDaMua()!=null) cu.setGiaDaMua(veMoi.getGiaDaMua());
            else if(changed) cu.setGiaDaMua(cu.laThuongGia()?cb.getGiaThuongGia():cb.getGiaPhoThong());
            dongBoDuLieu();
        });
    }

    public synchronized void xoaVe(String maVe) {
        transaction(() -> {
            VeMayBay veCanXoa = timVe(maVe);
            if (veCanXoa != null) {
                // SỬA LỖI: Xóa mã vé khỏi danh sách của Hành khách
                HanhKhach hk = timHanhKhach(veCanXoa.getCccdHanhKhach());
                if (hk != null) {
                    hk.xoaMaVe(maVe);
                }

                ChuyenBay cb = timChuyenBay(veCanXoa.getSoHieuChuyenBay());
                if (cb != null) {
                    cb.xoaVe(veCanXoa);
                }

                mapVe.remove(maVe);
            }
        });
    }

    public VeMayBay timVe(String maVe) {
        return maVe == null ? null : mapVe.get(maVe);
    }

    public List<VeMayBay> timVeTheoCccd(String cccd) {
        return mapVe.values().stream()
                .filter(ve -> ve.getCccdHanhKhach() != null && ve.getCccdHanhKhach().equals(cccd))
                .collect(Collectors.toList());
    }

    // ================= QUẢN LÝ THỐNG KÊ =============
    public double thongKeDoanhThuTheoThang(int thang, int nam) {
        return mapVe.values().stream()
                .filter(ve -> {
                    ChuyenBay cb = timChuyenBay(ve.getSoHieuChuyenBay());
                    return cb != null && cb.getThoiGianDi() != null
                            && cb.getThoiGianDi().getMonthValue() == thang
                            && cb.getThoiGianDi().getYear() == nam;
                })
                .mapToDouble(ve -> {
                    ChuyenBay cb = timChuyenBay(ve.getSoHieuChuyenBay());
                    return giaVe(ve);
                })
                .sum();
    }

    public double thongKeDoanhThuTheoHang(String maHang, int thang, int nam) {
        return mapVe.values().stream()
                .filter(ve -> {
                    ChuyenBay cb = timChuyenBay(ve.getSoHieuChuyenBay());
                    if (cb == null) {
                        return false;
                    }
                    MayBay mb = timMayBay(cb.getSoHieuMayBay());
                    return mb != null && Objects.equals(maHang,mb.getMaHang())
                            && cb.getThoiGianDi() != null
                            && cb.getThoiGianDi().getMonthValue() == thang
                            && cb.getThoiGianDi().getYear() == nam;
                })
                .mapToDouble(ve -> {
                    ChuyenBay cb = timChuyenBay(ve.getSoHieuChuyenBay());
                    return giaVe(ve);
                })
                .sum();
    }

    // ================ QUẢN LÝ HÀNH KHÁCH =============
    public synchronized void themHanhKhach(HanhKhach hk) {
        transaction(() -> {
            require(hk.getCccd()!=null && !hk.getCccd().isBlank() && !mapHanhKhach.containsKey(hk.getCccd()), "CCCD không hợp lệ hoặc trùng.");
            mapHanhKhach.put(hk.getCccd(), hk);
        });
    }

    public synchronized void suaHanhKhach(HanhKhach hkMoi) {
        transaction(() -> {
            HanhKhach hkCu = timHanhKhach(hkMoi.getCccd());
            if (hkCu != null) {
                hkCu.setHoTen(hkMoi.getHoTen()); // Giả định chỉ sửa họ tên
            }
        });
    }

    public synchronized void xoaHanhKhach(String cccd) {
        require(cccd != null && !cccd.isBlank(), "Mã không hợp lệ.");
        transaction(() -> {
            require(mapTaiKhoan.values().stream().noneMatch(t -> Objects.equals(t.getCccd(),cccd)), "Hành khách còn tài khoản đăng nhập.");
            HanhKhach hk = timHanhKhach(cccd);
            if (hk != null) {
                // Xóa tất cả vé liên quan
                new ArrayList<>(hk.getDanhSachMaVe()).forEach(this::xoaVe);
            }
            mapHanhKhach.remove(cccd);
        });
    }

    public HanhKhach timHanhKhach(String cccd) {
        return cccd == null ? null : mapHanhKhach.get(cccd);
    }

    public HanhKhach timHanhKhachTheoMaVe(String maVe) {
        VeMayBay ve = timVe(maVe);
        if (ve != null) {
            return timHanhKhach(ve.getCccdHanhKhach());
        }
        return null;
    }

    public List<HanhKhach> locHanhKhachTheoChuyenBay(String soHieu) {
        return mapVe.values().stream()
                .filter(ve -> ve.getSoHieuChuyenBay().equals(soHieu))
                .map(ve -> timHanhKhach(ve.getCccdHanhKhach()))
                .filter(Objects::nonNull).distinct().sorted(Comparator.comparing(HanhKhach::getHoTen, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .collect(Collectors.toList());
    }

    public List<HanhKhach> locHanhKhachTheoNgay(LocalDate ngay) {
        List<String> cccdHanhKhach = mapVe.values().stream()
                .filter(ve -> {
                    ChuyenBay cb = mapChuyenBay.get(ve.getSoHieuChuyenBay());
                    return cb != null && cb.getThoiGianDi() != null && cb.getThoiGianDi().toLocalDate().equals(ngay);
                })
                .map(VeMayBay::getCccdHanhKhach)
                .distinct()
                .collect(Collectors.toList());

        return cccdHanhKhach.stream()
                .map(this::timHanhKhach)
                .collect(Collectors.toList());
    }

    public List<HanhKhach> locHanhKhachTheoThang(int thang, int nam) {
        List<String> cccdHanhKhach = mapVe.values().stream()
                .filter(ve -> {
                    ChuyenBay cb = mapChuyenBay.get(ve.getSoHieuChuyenBay());
                    return cb != null && cb.getThoiGianDi() != null
                            && cb.getThoiGianDi().getMonthValue() == thang
                            && cb.getThoiGianDi().getYear() == nam;
                })
                .map(VeMayBay::getCccdHanhKhach)
                .distinct()
                .collect(Collectors.toList());

        return cccdHanhKhach.stream()
                .map(this::timHanhKhach)
                .collect(Collectors.toList());
    }

    // ================ QUẢN LÝ HÃNG HÀNG KHÔNG =============
    public synchronized void themHang(HangHangKhong hhk) {
        transaction(() -> {
            require(!mapHang.containsKey(hhk.getMaHang()), "Mã hãng đã tồn tại.");
            mapHang.put(hhk.getMaHang(), hhk);
        });
    }

    public synchronized void suaHang(HangHangKhong hhkMoi) {
        transaction(() -> {
            HangHangKhong hhkCu = timHang(hhkMoi.getMaHang());
            if (hhkCu != null) {
                hhkCu.capNhatThongTin(hhkMoi);
            }
        });
    }

    public synchronized void xoaHang(String maHang) {
        require(maHang != null && !maHang.isBlank(), "Mã không hợp lệ.");
        transaction(() -> {
            require(mapMayBay.values().stream().noneMatch(m -> Objects.equals(maHang,m.getMaHang())), "Hãng vẫn còn máy bay.");
            mapHang.remove(maHang);
        });
    }

    public HangHangKhong timHang(String maHang) {
        return maHang == null ? null : mapHang.get(maHang);
    }

    // ================ QUẢN LÝ MÁY BAY =============
    public synchronized void themMayBay(MayBay mb) {
        transaction(() -> {
            require(timHang(mb.getMaHang()) != null && !mapMayBay.containsKey(mb.getSoHieuMayBay()), "Hãng không tồn tại hoặc mã máy bay trùng.");
            mapMayBay.put(mb.getSoHieuMayBay(), mb);
            dongBoDuLieu();
        });
    }

    public synchronized void suaMayBay(MayBay mbMoi) {
        transaction(() -> {
            MayBay mbCu = timMayBay(mbMoi.getSoHieuMayBay());
            if (mbCu != null) {
                require(timHang(mbMoi.getMaHang()) != null, "Hãng không tồn tại.");
                mbCu.capNhatThongTin(mbMoi);
                dongBoDuLieu();
            }
        });
    }

    public synchronized void xoaMayBay(String soHieu) {
        require(soHieu != null && !soHieu.isBlank(), "Mã không hợp lệ.");
        transaction(() -> {
            require(mapChuyenBay.values().stream().noneMatch(f -> Objects.equals(soHieu,f.getSoHieuMayBay())), "Máy bay vẫn còn chuyến bay.");
            mapMayBay.remove(soHieu);
            dongBoDuLieu();
        });
    }

    public MayBay timMayBay(String soHieu) {
        return soHieu == null ? null : mapMayBay.get(soHieu);
    }

    // ================ QUẢN LÝ TÀI KHOẢN =============
    public synchronized void themTaiKhoan(TaiKhoan tk) {
        transaction(() -> {
            require(tk != null && tk.getTenDangNhap()!=null && !tk.getTenDangNhap().isBlank() && tk.getLoaiTaiKhoan()!=null, "Tài khoản không hợp lệ.");
            require(!mapTaiKhoan.containsKey(tk.getTenDangNhap()), "Tên đăng nhập đã tồn tại.");
            if (!tk.laAdmin()) {
                require(tk.getCccd()!=null && tk.getCccd().matches("[0-9]{12}") && tk.getHoTen()!=null && !tk.getHoTen().isBlank(), "Tài khoản USER cần CCCD 12 số và họ tên.");
                require(mapTaiKhoan.values().stream().noneMatch(t -> Objects.equals(t.getCccd(),tk.getCccd())), "CCCD đã được đăng ký.");
            }
            HanhKhach existing = timHanhKhach(tk.getCccd());
            require(existing == null || tk.laAdmin() || util.SearchText.normalize(existing.getHoTen()).equals(util.SearchText.normalize(tk.getHoTen())), "Tên không khớp hành khách đã có.");
            mapTaiKhoan.put(tk.getTenDangNhap(), tk);
            if (tk.getLoaiTaiKhoan() == TaiKhoan.LoaiTaiKhoan.USER) {
                // Khi tạo tài khoản user, tự động tạo một hành khách tương ứng
                HanhKhach hk = new HanhKhach(tk.getCccd(), tk.getHoTen());
                if (!mapHanhKhach.containsKey(hk.getCccd())) {
                    themHanhKhach(hk);
                }
            }
        });
    }

    public synchronized void suaTaiKhoan(TaiKhoan tkMoi) {
        transaction(() -> {
            TaiKhoan tkCu = timTaiKhoan(tkMoi.getTenDangNhap());
            if (tkCu != null) {
                if (tkCu != tkMoi) {
                    if (tkMoi.getHoTen()==null) tkMoi.setHoTen(tkCu.getHoTen());
                    if (tkMoi.getCccd()==null) tkMoi.setCccd(tkCu.getCccd());
                    require(tkCu.getCccd()==null || Objects.equals(tkCu.getCccd(),tkMoi.getCccd()), "Không thể đổi CCCD đã liên kết vé.");
                    require(!tkCu.laAdmin() || tkMoi.laAdmin() || mapTaiKhoan.values().stream().filter(TaiKhoan::laAdmin).count()>1, "Không thể bỏ quyền admin cuối cùng.");
                    if (!tkMoi.laAdmin()) {
                        require(tkMoi.getCccd()!=null && tkMoi.getCccd().matches("[0-9]{12}") && tkMoi.getHoTen()!=null && !tkMoi.getHoTen().isBlank(), "USER cần CCCD và họ tên.");
                        require(mapTaiKhoan.values().stream().noneMatch(t -> t != tkCu && Objects.equals(t.getCccd(),tkMoi.getCccd())), "CCCD đã được đăng ký.");
                        HanhKhach existingPassenger = timHanhKhach(tkMoi.getCccd());
                    require(tkCu.getCccd()!=null || existingPassenger==null || util.SearchText.normalize(existingPassenger.getHoTen()).equals(util.SearchText.normalize(tkMoi.getHoTen())), "Tên không khớp hành khách đã có.");
                    if (existingPassenger == null) themHanhKhach(new HanhKhach(tkMoi.getCccd(),tkMoi.getHoTen()));
                    }
                    tkCu.capNhatThongTin(tkMoi);
                    HanhKhach linked = timHanhKhach(tkCu.getCccd());
                    if (linked != null && tkCu.getHoTen()!=null) linked.setHoTen(tkCu.getHoTen());
                }

            }
        });
    }

    public synchronized void xoaTaiKhoan(String tenDangNhap) {
        require(tenDangNhap != null && !tenDangNhap.isBlank(), "Mã không hợp lệ.");
        transaction(() -> {
            TaiKhoan tkCanXoa = mapTaiKhoan.get(tenDangNhap);

            if (tkCanXoa != null) {
                require(!tkCanXoa.laAdmin() || mapTaiKhoan.values().stream().filter(TaiKhoan::laAdmin).count()>1, "Không thể xóa admin cuối cùng.");
                // Giữ hành khách/vé lịch sử khi xóa tài khoản đăng nhập.
                mapTaiKhoan.remove(tenDangNhap);
            }
        });
    }

    public TaiKhoan timTaiKhoan(String tenDangNhap) {
        return tenDangNhap == null ? null : mapTaiKhoan.get(tenDangNhap);
    }

    public boolean kiemTraDangNhap(String tenDangNhap, String matKhau) {
        TaiKhoan tk = timTaiKhoan(tenDangNhap);
        return tk != null && tk.kiemTraMatKhau(matKhau);
    }

    // ============== TIỆN ÍCH =============
    public List<ChuyenBay> getDanhSachChuyenBay() {
        return new ArrayList<>(mapChuyenBay.values());
    }

    public List<VeMayBay> getDanhSachVe() {
        return new ArrayList<>(mapVe.values());
    }

    public List<HanhKhach> getDanhSachHanhKhach() {
        return mapHanhKhach.values().stream().sorted(Comparator.comparing(HanhKhach::getHoTen, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)).thenComparing(HanhKhach::getCccd)).collect(Collectors.toCollection(ArrayList::new));
    }

    public List<HangHangKhong> getDanhSachHang() {
        return mapHang.values().stream().sorted(Comparator.comparing(HangHangKhong::getTenHang,Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))).collect(Collectors.toCollection(ArrayList::new));
    }

    public List<MayBay> getDanhSachMayBay() {
        return new ArrayList<>(mapMayBay.values());
    }

    public List<TaiKhoan> getDanhSachTaiKhoan() {
        return new ArrayList<>(mapTaiKhoan.values());
    }

    public List<String> goiYMaChuyenBay(String tuKhoa) {
        return mapChuyenBay.values().stream()
                .map(ChuyenBay::getSoHieuChuyenBay)
                .filter(ma -> util.SearchText.normalize(ma).contains(util.SearchText.normalize(tuKhoa)))
                .collect(Collectors.toList());
    }

    public List<String> goiYTenHangHangKhong(String tuKhoa) {
        return mapHang.values().stream()
                .map(HangHangKhong::getTenHang)
                .filter(ten -> util.SearchText.normalize(ten).contains(util.SearchText.normalize(tuKhoa)))
                .collect(Collectors.toList());
    }

    public Map<String, Map<String, Integer>> thongKeSoVeConLaiTheoNgay(LocalDate ngay) {
        Map<String, Map<String, Integer>> ketQua = new TreeMap<>();
        for (ChuyenBay cb : mapChuyenBay.values()) {
            if (cb.getThoiGianDi() != null && cb.getThoiGianDi().toLocalDate().equals(ngay)) {
                int phoThongCon = cb.getSoPhoThong() - cb.getSoVeDaBanPhoThong();
                int thuongGiaCon = cb.getSoThuongGia() - cb.getSoVeDaBanThuongGia();
                Map<String, Integer> thongTin = new HashMap<>();
                thongTin.put("PHO_THONG", phoThongCon);
                thongTin.put("THUONG_GIA", thuongGiaCon);
                ketQua.put(cb.getSoHieuChuyenBay(), thongTin);
            }
        }
        return ketQua;
    }

    public Map<String, Double> thongKeDoanhThuTheoTungHang(int thang, int nam) {
        Map<String, Double> doanhThuMoiHang = new TreeMap<>();

        for (HangHangKhong hhk : mapHang.values()) {
            double tongDoanhThu = hhk.getDanhSachChuyenBay().stream()
                    .filter(cb -> cb.getThoiGianDi() != null
                    && cb.getThoiGianDi().getMonthValue() == thang
                    && cb.getThoiGianDi().getYear() == nam)
                    .mapToDouble(cb -> {
                        return cb.getDanhSachVe().stream()
                                .mapToDouble(ve -> {
                                    return giaVe(ve);
                                }).sum();
                    }).sum();
            doanhThuMoiHang.put(hhk.getMaHang(), tongDoanhThu);
        }
        return doanhThuMoiHang;
    }

    public Map<LocalDate, Double> thongKeDoanhThuTheoNgay(String maHang, int thang, int nam) {
        Map<LocalDate, Double> doanhThuTheoNgay = new TreeMap<>();
        // Lọc các chuyến bay của hãng trong đúng tháng và năm
        List<ChuyenBay> chuyenBayPhuHop = locChuyenBayTheoHang(maHang).stream()
                .filter(cb -> cb.getThoiGianDi().getMonthValue() == thang && cb.getThoiGianDi().getYear() == nam)
                .collect(Collectors.toList());

        // Tính tổng doanh thu cho mỗi ngày
        for (ChuyenBay cb : chuyenBayPhuHop) {
            LocalDate ngay = cb.getThoiGianDi().toLocalDate();
            double doanhThuChuyenBay = cb.getDanhSachVe().stream()
                    .mapToDouble(ve -> {
                        return giaVe(ve);
                    })
                    .sum();

            // Cộng dồn doanh thu vào ngày tương ứng
            doanhThuTheoNgay.merge(ngay, doanhThuChuyenBay, Double::sum);
        }

        return doanhThuTheoNgay;
    }

    public List<ChuyenBay> locChuyenBayTheoNgayDen(LocalDate ngay) {
        return getDanhSachChuyenBay().stream().filter(f -> f.getThoiGianDen()!=null && f.getThoiGianDen().toLocalDate().equals(ngay)).toList();
    }
    public Map<String, Double> thongKeDoanhThuTheoNam(int nam) {
        Map<String,Double> result = new TreeMap<>();
        for (var h : mapHang.values()) {
            double total=0; for (int month=1; month<=12; month++) total+=thongKeDoanhThuTheoHang(h.getMaHang(),month,nam);
            result.put(h.getMaHang(),total);
        }
        return result;
    }
    public synchronized void luuToanBoDuLieuVaoFile() {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("chuyenbay.json", getDanhSachChuyenBay()); data.put("ve.json", getDanhSachVe());
        data.put("hanhkhach.json", getDanhSachHanhKhach()); data.put("hang.json", getDanhSachHang());
        data.put("maybay.json", getDanhSachMayBay()); data.put("taikhoan.json", getDanhSachTaiKhoan());
        FileIOUtil.saveSnapshot(data);
    }

    @Override
    public String toString() {
        return "QuanLyHeThongDatVe{"
                + "\nChuyenBay=" + mapChuyenBay.values()
                + ",\nVe=" + mapVe.values()
                + ",\nHanhKhach=" + mapHanhKhach.values()
                + ",\nHangHangKhong=" + mapHang.values()
                + ",\nMayBay=" + mapMayBay.values()
                + ",\nTaiKhoan=" + mapTaiKhoan.values()
                + '}';
    }

    public List<String> getDanhSachDiaDiem() {
        // Sử dụng Stream API để xử lý
        return this.mapChuyenBay.values().stream()
                // Tạo một luồng chứa tất cả các điểm đi và điểm đến
                .flatMap(cb -> Stream.of(cb.getDiemDi(), cb.getDiemDen()))
                // Loại bỏ các tên bị trùng lặp
                .distinct()
                // Sắp xếp theo thứ tự alphabet
                .sorted()
                // Gom kết quả lại thành một danh sách
                .collect(Collectors.toList());
    }
}
