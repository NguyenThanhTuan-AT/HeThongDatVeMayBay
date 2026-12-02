# FlightDesk v2 — Hệ thống quản lý và đặt vé máy bay

Bản nâng cấp trên mã nguồn `DoAn_final.zip` (commit gốc `9aa64da`, repository `NguyenThanhTuan-AT/HeThongDatVeMayBay`). Giữ Java Core, Swing, MVC hiện có và xuất Excel; không yêu cầu máy chủ hay cơ sở dữ liệu để chạy demo.

## 1. Chạy trên Windows / Linux / macOS

Cài JDK 21 (biên dịch tương thích Java 17) và Apache Maven 3.9+. Mở terminal tại thư mục có `pom.xml`. Lần đầu build cần Internet để tải dependencies.

```sh
java -version
mvn -version
mvn clean verify
java -jar target/flightdesk-2.0.0.jar
```

Có thể mở thư mục dưới dạng Maven project trong NetBeans/IntelliJ IDEA. Không cần cấu hình đường dẫn JAR cá nhân. Không dùng `build.xml` hoặc cấu hình Ant/NetBeans cũ. Các file `.form` được giữ để tham khảo giao diện cũ; nếu tái sinh mã từ GUI Builder có thể mất các sửa đổi trong Java.

## 2. Demo không dùng dữ liệu cá nhân

Lần chạy đầu, nếu chưa có dữ liệu, ứng dụng sinh một hãng, một máy bay, ba chuyến bay bắt đầu từ ngày mai, hai tài khoản mẫu. Tìm Hà Nội → TP. Hồ Chí Minh, để trống ngày và chọn giờ 0. Mỗi lần đặt vé chỉ dành cho một hành khách.

| Vai trò | Tên đăng nhập | Mật khẩu demo |
|---|---|---|
| Admin | `admin` | `DemoAdmin2026!` |
| User | `demo` | `DemoUser2026!` |

Chỉ dùng các mật khẩu này cho demo cục bộ, đổi trước khi dùng với dữ liệu thật. ZIP không chứa 6 file JSON gốc, `.git`, mật khẩu gốc, CCCD gốc hoặc thư mục build. Dữ liệu runtime được gitignore.

## 3. Nhập dữ liệu cũ an toàn

1. Sao lưu thư mục `data` gốc vào vị trí không đồng bộ public GitHub. Đóng ứng dụng cũ và mới.
2. Để thử demo mà không đụng dữ liệu thật, chạy như mục 1 trong thư mục mới. Để nhập dữ liệu cũ, tạo một thư mục riêng và chép **đủ 6 file JSON cũ** vào đó (`ChuyenBay.json`, `ve.json`, `HanhKhach.json`, `hang.json`, `MayBay.json`, `TaiKhoan.json`). Không chép `system.json` từ demo vào cùng thư mục.
3. Chạy `java -Dflightdesk.data=path-to-data -jar target/flightdesk-2.0.0.jar` (đặt dấu ngoặc kép cho đối số nếu đường dẫn có khoảng trắng). Đọc file không phân biệt chữ hoa/thường; lưu snapshot `system.json` UTF-8 thay thế nguyên tử nếu hệ thống file hỗ trợ. Không tự ghi đè file JSON cũ.
4. Kiểm tra số vé, hành khách, chuyến bay, giá vé, đăng nhập. Các chuyến bay mẫu năm 2025 của ZIP là lịch sử; không đặt vé cho chuyến đã khởi hành. Tạo chuyến bay tương lai để thử đặt vé. Mật khẩu cũ được băm khi nhập vào snapshot, nhưng các file cũ vẫn chứa bản thô: bảo vệ bản sao và xóa bản sao plaintext khỏi thư mục chạy khi đã xác minh migration, không đưa lên GitHub. Giá vé lịch sử không có trong schema gốc nên được ước tính từ giá chuyến bay lúc nhập lần đầu; không thể khôi phục giá mua thật nếu đã thay đổi trước đây.

Ứng dụng chỉ dành cho một tiến trình desktop tại một thời điểm, không có cơ chế lock nhiều tiến trình. Nếu đọc JSON lỗi/thiếu, ứng dụng báo lỗi thay vì khởi tạo đè dữ liệu. Không nên sử dụng tài khoản demo trên hệ thống thực tế.

## 4. Thay đổi chính

- Maven + UTF-8 + FlatLaf: bỏ cấu hình JAR phụ thuộc đường dẫn máy tác giả, giao diện sáng hiện đại hơn trên Swing.
- PBKDF2-HMAC-SHA256, salt riêng, 600.000 vòng, không hiện hoặc xuất mật khẩu/hash trong bảng tài khoản và Excel; chuyển dữ liệu cũ sang hash. Mật khẩu mới tối thiểu 8 ký tự ở màn hình đăng ký/đổi mật khẩu/admin.
- Mỗi lần mở, dựng lại các liên kết hãng–máy bay–chuyến bay và hành khách–vé từ danh sách gốc; không serialize danh sách lồng trùng. Kiểm tra sức chứa từng hạng, mã trùng, liên kết và thời điểm trước khi đặt vé; giữ giá đã bán riêng trên vé.
- Đặt vé được lưu ngay; hủy vé, đăng ký, đổi thông tin và quản trị gọi lưu snapshot. Snapshot chung loại bỏ trường hợp một số danh sách được ghi trước những danh sách khác. Một số thao tác quản trị vẫn thay đổi đối tượng trong RAM trước khi lưu, cần mở lại nếu gặp lỗi ghi.
- Admin thêm vé qua CCCD đã đăng ký, sửa chuyến/hạng/giá từng vé, xóa; không sửa giá toàn bộ chuyến bay khi sửa một vé. Khi đổi hạng, admin có thể nhập giá mới trên trường giá vé.
- Tìm kiếm địa điểm không dấu, lọc giờ khởi hành; Admin lọc ngày đi/ngày đến (nhập `yyyy-MM-dd`, có thể thêm giờ `HH:mm`), hãng và chuyến còn ghế; báo cáo tháng/năm, xuất XLSX từ dữ liệu lọc.
- `TreeMap` cho thứ tự theo mã ổn định; danh sách hành khách/hãng được sắp theo tên; không tuyên bố đo benchmark hiệu năng.

## 5. Kiểm thử và giới hạn

`mvn clean verify` chạy 6 bài JUnit (đăng nhập, snapshot/đọc lại, đặt/hủy/hết ghế, giá vé và báo cáo, ràng buộc, tìm kiếm, JSON hỏng). GitHub Actions chạy build khi push/PR.

Kiểm tra đã thực hiện tại môi trường tạo bản nâng cấp: Java 21, `javac --release 17` cho model và PasswordHash/SearchText với lớp giả lập FileIOUtil; 15 assertions/kiểm tra nghiệp vụ chạy PASS. Không có Maven hoặc các JAR ngoài, DNS Maven Central không truy cập được; chưa chạy JUnit với Gson thật, chưa chạy toàn bộ Maven build, chưa kiểm thử giao diện FlatLaf/Excel. Bản này là mã nguồn nâng cấp, không phải JAR đã xác minh. Các kiểm thử thủ công cần chạy: đăng nhập cả hai vai trò, đặt và hủy vé rồi khởi động lại, đổi hạng khi đủ/hết ghế, thêm/sửa/xóa hãng/máy bay/chuyến bay, kiểm tra lỗi ngày giờ, báo cáo tháng/năm và xuất XLSX.

Chưa triển khai Spring Boot/REST, cơ sở dữ liệu, thanh toán thật, mã QR, timezone theo sân bay, audit log hoặc phân quyền ở tầng API. Giữ `LocalDateTime` và `double` để tương thích bản Java Core; doanh thu hiện tính theo ngày khởi hành, không phải ngày thanh toán. Chưa có bài kiểm thử tích hợp migration đối với dữ liệu thật của người dùng. Tương lai có thể nâng sang BigDecimal, ZonedDateTime, repository/service tách riêng, SQLite/PostgreSQL, kiểm thử UI.

## 6. Đưa lên GitHub không mất lịch sử

Repository gốc xác minh qua `.git/config` và commit `9aa64da`. Remote mặc định tại thời điểm kiểm tra là `master`, nhánh `main` trong ZIP không truy xuất được trên GitHub. Không xóa repo hay force-push.

```sh
git clone https://github.com/NguyenThanhTuan-AT/HeThongDatVeMayBay.git FlightDesk-GitHub
cd FlightDesk-GitHub
git switch -c upgrade/flightdesk-v2
```

Chép toàn bộ **nội dung** thư mục giải nén v2 (bao gồm `pom.xml`, `.gitignore`, `src`, `tests`, `.github`, `README.md`) vào thư mục clone mới, không chép `.git` hoặc dữ liệu cũ. Giữ bản gốc ở thư mục riêng. Nếu clone có file dữ liệu hoặc build đã được track, bỏ track sau khi đã sao lưu (không xóa bản local):

```sh
git rm -r --cached --ignore-unmatch data build dist nbproject/private
git status
mvn clean verify
git add .
git diff --cached --stat
git commit -m "Upgrade FlightDesk Java desktop application"
git push -u origin upgrade/flightdesk-v2
```

Tạo pull request vào `master`, kiểm tra CI và merge khi hài lòng. Không commit file `data/`, mật khẩu, CCCD, hoặc JAR. Vì dữ liệu cũ có thể đã tồn tại trong lịch sử public, bỏ track không xóa lịch sử; nếu mật khẩu thật đã lộ, đổi mật khẩu ngay và cân nhắc chuyển repo sang private, xử lý lịch sử riêng.
