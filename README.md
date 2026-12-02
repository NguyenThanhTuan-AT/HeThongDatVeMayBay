# FlightDesk v2 — Hệ thống quản lý và đặt vé máy bay

Ứng dụng desktop quản lý bán vé máy bay xây dựng bằng **Java 17**, **Java Swing** kết hợp **FlatLaf**, theo mô hình **MVC**, lưu trữ dữ liệu cục bộ bằng JSON snapshot (không cần cài đặt cơ sở dữ liệu hay máy chủ rời) và hỗ trợ xuất báo cáo Excel (`.xlsx`).

---

## 1. Công nghệ sử dụng

- **Ngôn ngữ & Build**: Java 17+, Apache Maven 3.9+
- **Giao diện**: Java Swing + [FlatLaf 3.6.2](https://www.formdev.com/flatlaf/) (hỗ trợ chế độ Sáng / Tối qua menu **Giao diện**, tự động chọn font hỗ trợ tiếng Việt) + JCalendar 1.4
- **Lưu trữ dữ liệu**: JSON với [Gson 2.13.2](https://github.com/google/gson)
- **Xuất báo cáo**: [Apache POI (`poi-ooxml` 5.5.1)](https://poi.apache.org/)
- **Kiểm thử**: JUnit 5 (`junit-jupiter` 5.13.4)

---

## 2. Tính năng chính

### Phân hệ Hành khách (User)
- Đăng ký tài khoản (kiểm tra CCCD 12 số, mật khẩu tối thiểu 8 ký tự), đăng nhập, đổi mật khẩu và cập nhật thông tin cá nhân (họ tên, email, số điện thoại, ngày sinh).
- Tìm kiếm chuyến bay theo điểm đi / điểm đến (gợi ý AutoComplete và tìm kiếm tiếng Việt không dấu), ngày đi, giờ khởi hành và số lượng vé (1–9 vé/lần).
- Đặt vé cá nhân hoặc đặt nhóm nhiều hành khách trong cùng hạng vé (kiểm tra sức chứa từng hạng Phổ thông/Thương gia, chống trùng CCCD trên cùng chuyến bay, lưu giá mua tại thời điểm đặt).
- Xem danh sách vé đã đặt theo tài khoản người đặt, xem chi tiết vé điện tử và hủy vé trước giờ khởi hành.

### Phân hệ Quản trị (Admin)
- Quản lý **Hãng hàng không**, **Máy bay**, **Chuyến bay** (kiểm tra trùng lịch bay trên cùng máy bay, không cho giảm số ghế dưới số vé đã bán, đánh dấu chuyến bay đã cất cánh).
- Quản lý **Vé máy bay** (tạo vé theo CCCD hành khách đã đăng ký, sửa chuyến bay / hạng vé / giá vé riêng lẻ), **Hành khách** và **Tài khoản** (không cho xóa tài khoản admin cuối cùng).
- Thống kê vé còn lại theo ngày và báo cáo doanh thu theo tháng, theo năm hoặc theo từng hãng.
- Tìm kiếm, phân trang và xuất dữ liệu đang lọc ra file Excel (`.xlsx`), không xuất mật khẩu hoặc hash tài khoản.

### Bảo mật & Lưu trữ dữ liệu
- Mật khẩu được băm bằng **PBKDF2-HMAC-SHA256** (salt ngẫu nhiên 16 byte, 600.000 vòng lặp); tự động chuyển đổi mật khẩu dạng thô từ dữ liệu cũ sang hash khi nhập lần đầu.
- Toàn bộ 6 danh sách dữ liệu được lưu tập trung trong `data/system.json` (UTF-8) bằng cơ chế ghi nguyên tử qua file tạm, tự động khôi phục các liên kết giữa Hãng – Máy bay – Chuyến bay – Vé – Hành khách khi khởi động.

---

## 3. Cài đặt và chạy ứng dụng

### Yêu cầu
- **JDK 17 trở lên** (khuyến nghị JDK 21)
- **Apache Maven 3.9+**

### Build và chạy bằng Maven
Mở terminal tại thư mục gốc chứa `pom.xml`:

```sh
mvn clean verify
java -jar target/flightdesk-2.0.0.jar
```

Hoặc mở thư mục dưới dạng **Maven Project** trong **NetBeans** / **IntelliJ IDEA** và chạy lớp `main.Main`.

> **Lưu ý**: Thư mục `data/` (chứa dữ liệu runtime) và `target/` được bỏ qua trong `.gitignore`. Các file `.form` được giữ lại để tham khảo layout Swing; nếu chỉnh sửa lại bằng GUI Builder cần lưu ý để không ghi đè các xử lý viết tay trong `.java`.

---

## 4. Dữ liệu demo mặc định

Ở lần chạy đầu tiên (khi chưa có `data/system.json` hay dữ liệu JSON cũ), hệ thống tự sinh 1 hãng (`FD`), 1 máy bay (`FD-A01`), 3 chuyến bay mẫu từ ngày kế tiếp và 2 tài khoản demo:

| Vai trò | Tên đăng nhập | Mật khẩu demo |
|---|---|---|
| Admin | `admin` | `DemoAdmin2026!` |
| User | `demo` | `DemoUser2026!` |

> Chỉ dùng các tài khoản trên cho mục đích thử nghiệm cục bộ; hãy đổi mật khẩu trước khi sử dụng với dữ liệu thật.

---

## 5. Nhập dữ liệu từ phiên bản cũ (tùy chọn)

1. Sao lưu thư mục dữ liệu cũ trước khi thao tác.
2. Tạo một thư mục riêng và chép đủ 6 file JSON cũ vào đó: `ChuyenBay.json`, `ve.json`, `HanhKhach.json`, `hang.json`, `MayBay.json`, `TaiKhoan.json` (không chép sẵn `system.json` vào chung).
3. Chạy ứng dụng với tham số trỏ tới thư mục dữ liệu:
   ```sh
   java -Dflightdesk.data="duong-dan-toi-thu-muc-data" -jar target/flightdesk-2.0.0.jar
   ```
4. Hệ thống đọc không phân biệt hoa/thường tên file, băm mật khẩu cũ sang PBKDF2 và lưu thành `system.json` mới mà không ghi đè các file cũ. Sau khi kiểm tra xong, hãy xóa các file JSON cũ chứa mật khẩu thô khỏi thư mục chạy.

---

## 6. Cấu trúc thư mục

```text
HeThongDatVeMayBay/
├── pom.xml                  # Cấu hình Maven, dependencies và đóng gói shaded JAR
├── nbactions.xml            # Cấu hình Run/Debug cho NetBeans Maven
├── .gitignore               # Bỏ qua target/, data/, file build và .xlsx
├── src/
│   ├── main/Main.java       # Điểm khởi chạy ứng dụng và cài đặt giao diện
│   ├── model/               # Thực thể nghiệp vụ & điều phối trung tâm (QuanLyChung)
│   ├── util/                # Lưu trữ JSON, PBKDF2, UITheme, tìm kiếm không dấu, xuất Excel
│   └── view/                # Giao diện Swing cho Admin, User và các hộp thoại phụ
└── tests/
    └── model/QuanLyChungTest.java  # 8 bài kiểm thử đơn vị JUnit 5
```

---

## 7. Kiểm thử và giới hạn hiện tại

- Chạy `mvn clean verify` để thực thi 8 bài test trong `tests/model/QuanLyChungTest.java` (xác thực & băm mật khẩu, lưu/đọc lại snapshot, đặt vé đơn & đặt nhóm nhiều vé, giá vé & thống kê doanh thu, ràng buộc xóa/trùng lịch máy bay, chuẩn hóa tiếng Việt và bảo vệ snapshot lỗi).
- Hiện tại ứng dụng hoạt động ở chế độ desktop đơn tiến trình; doanh thu được thống kê theo ngày khởi hành của chuyến bay và chưa tích hợp CSDL quan hệ (SQLite/PostgreSQL), API server hay thanh toán trực tuyến.
