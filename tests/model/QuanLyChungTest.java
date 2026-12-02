package model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.time.*;
import util.PasswordHash;
import util.SearchText;
import static org.junit.jupiter.api.Assertions.*;

class QuanLyChungTest {
    @TempDir Path temp;
    private QuanLyChung q;
    private String id;
    @BeforeEach void setup() {
        System.setProperty("flightdesk.data", temp.toString());
        q = new QuanLyChung(); id = q.timTaiKhoan("demo").getCccd();
    }
    @AfterEach void cleanup() { System.clearProperty("flightdesk.data"); }
    private ChuyenBay flight() {
        var day = LocalDateTime.now().plusDays(4).withSecond(0).withNano(0);
        var f = new ChuyenBay("T01", "FD-A01", "A", "B", day, day.plusHours(1), 1, 1, 100, 200);
        q.themChuyenBay(f); return f;
    }
    @Test void loginAndStorage() throws Exception {
        assertTrue(q.kiemTraDangNhap("demo", "DemoUser2026!"));
        assertFalse(q.kiemTraDangNhap("demo", "wrong"));
        String snapshot = Files.readString(temp.resolve("system.json"));
        assertFalse(snapshot.contains("DemoUser2026!")); assertTrue(snapshot.contains("pbkdf2-sha256"));
        assertTrue(new QuanLyChung().kiemTraDangNhap("demo", "DemoUser2026!"));
    }
    @Test void bookingCapacityAndReload() {
        ChuyenBay f = flight(); VeMayBay v = q.datVe(id, f.getSoHieuChuyenBay(), VeMayBay.HangVe.PHO_THONG);
        assertThrows(IllegalArgumentException.class, () -> q.datVe(id, "T01", VeMayBay.HangVe.PHO_THONG));
        assertThrows(IllegalArgumentException.class, () -> q.datVe("missing", "T01", VeMayBay.HangVe.THUONG_GIA));
        var reloaded = new QuanLyChung(); assertEquals(1, reloaded.timChuyenBay("T01").getSoVeDaBan());
        assertEquals(1, reloaded.timVeTheoCccd(id).size());
        reloaded.xoaVe(v.getMaVe()); reloaded.luuToanBoDuLieuVaoFile();
        assertEquals(0, new QuanLyChung().timChuyenBay("T01").getSoVeDaBan());
    }
    @Test void fareSnapshotAndAnnualReport() {
        var f = flight(); var v = q.datVe(id,"T01",VeMayBay.HangVe.PHO_THONG);
        f.setGiaPhoThong(300); assertEquals(100.0,q.giaVe(v));
        q.suaVe(new VeMayBay(v.getMaVe(),"T01",VeMayBay.HangVe.THUONG_GIA,id));
        assertEquals(0,f.getSoVeDaBanPhoThong()); assertEquals(1,f.getSoVeDaBanThuongGia());
        assertEquals(200.0,q.thongKeDoanhThuTheoNam(f.getThoiGianDi().getYear()).get("FD"));
    }
    @Test void protectRelations() {
        assertThrows(IllegalArgumentException.class,()->q.xoaHang("FD"));
        assertThrows(IllegalArgumentException.class,()->q.xoaMayBay("FD-A01"));
        assertThrows(IllegalArgumentException.class,()->q.xoaTaiKhoan("admin"));
        var f=flight(); assertTrue(q.locChuyenBayTheoNgayDen(f.getThoiGianDen().toLocalDate()).contains(f));
    }
    @Test void unicodeAndSalt() {
        assertEquals("da nang",SearchText.normalize("Đà Nẵng"));
        String a=PasswordHash.encode("secret123"), b=PasswordHash.encode("secret123");
        assertNotEquals(a,b); assertTrue(PasswordHash.verify("secret123",a)); assertFalse(PasswordHash.verify("wrong",a));
    }
    @Test void corruptSnapshotMustNotBeOverwritten() throws Exception {
        Path path=temp.resolve("system.json"); Files.writeString(path,"broken");
        assertThrows(RuntimeException.class,QuanLyChung::new); assertEquals("broken",Files.readString(path));
    }
    @Test void groupBookingAndOwnershipSurviveReload() {
        var day = LocalDateTime.now().plusDays(8).withSecond(0).withNano(0);
        q.themChuyenBay(new ChuyenBay("GROUP", "FD-A01", "A", "B", day, day.plusHours(1), 1, 3, 100, 200));
        var owner = new HanhKhach(id, q.timTaiKhoan("demo").getHoTen());
        var guest = new HanhKhach("000000000002", "Khách Hai");
        assertThrows(IllegalArgumentException.class, () -> q.datNhieuVe(id,"GROUP",VeMayBay.HangVe.THUONG_GIA,java.util.List.of(owner,guest)));
        assertNull(q.timHanhKhach(guest.getCccd()));
        var tickets = q.datNhieuVe(id,"GROUP",VeMayBay.HangVe.PHO_THONG,java.util.List.of(owner,guest));
        assertEquals(2,tickets.size());
        var reload = new QuanLyChung();
        assertEquals(2,reload.timVeCuaNguoiDat(id).size());
        assertEquals(2,reload.timChuyenBay("GROUP").getSoVeDaBanPhoThong());
        assertThrows(IllegalArgumentException.class, () -> reload.huyVeCuaNguoiDat(guest.getCccd(),tickets.get(1).getMaVe()));
        reload.huyVeCuaNguoiDat(id,tickets.get(1).getMaVe());
        assertEquals(1,new QuanLyChung().timVeCuaNguoiDat(id).size());
    }
    @Test void aircraftScheduleConflictAndProfilePersistence() {
        var day = LocalDateTime.now().plusDays(8).withSecond(0).withNano(0);
        q.themChuyenBay(new ChuyenBay("SCHED", "FD-A01", "A", "B", day, day.plusHours(2),1,3,100,200));
        assertThrows(IllegalArgumentException.class, () -> q.themChuyenBay(new ChuyenBay("OVER", "FD-A01", "A", "B", day.plusMinutes(30), day.plusHours(3),1,3,100,200)));
        q.themChuyenBay(new ChuyenBay("EDGE", "FD-A01", "B", "C", day.plusHours(2), day.plusHours(3),1,3,100,200));
        assertThrows(IllegalArgumentException.class, () -> q.suaChuyenBay(new ChuyenBay("EDGE", "FD-A01", "B", "C", day.plusHours(1), day.plusHours(3),1,3,100,200)));
        var tk=q.timTaiKhoan("demo");
        assertThrows(IllegalArgumentException.class, () -> tk.capNhatHoSo("bad","0912345678",LocalDate.of(2000,1,1)));
        tk.capNhatHoSo("demo@example.com","0912345678",LocalDate.of(2000,1,1));
        q.capNhatHoTen("demo","Tên Mới");
        var reload=new QuanLyChung();
        assertEquals("demo@example.com",reload.timTaiKhoan("demo").getEmail());
        assertEquals("0912345678",reload.timTaiKhoan("demo").getSoDienThoai());
        assertEquals(LocalDate.of(2000,1,1),reload.timTaiKhoan("demo").getNgaySinh());
        assertEquals("Tên Mới",reload.timHanhKhach(id).getHoTen());
    }
}
