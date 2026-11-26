HUONG DAN CHAY FRONTEND JSP - QUAN LY THANH TOAN HOC PHI

1. PHIEN BAN
- Maven Web Application, Java 17.
- Apache Tomcat 10.1 (Jakarta Servlet 6.0).
- JSP + HTML + CSS + JavaScript.
- Không có backend nghiệp vụ và không kết nối database ở phiên bản này.

2. MO BANG NETBEANS
- Giải nén toàn bộ thư mục QuanLyThanhToanHocPhi_JSP.
- NetBeans: File > Open Project.
- Chọn thư mục chứa pom.xml (QuanLyThanhToanHocPhi_JSP).
- Đảm bảo Tomcat 10.1 đã được đăng ký trong Tools > Servers.
- Chuột phải project > Properties > Run, chọn Apache Tomcat nếu cần.
- Run Project.
- Mở http://localhost:8080/QuanLyThanhToanHocPhi/

3. TAI KHOAN DEMO
- Sinh viên: an.nv / nhập mật khẩu bất kỳ / vai trò Sinh viên.
- Cán bộ: ha.lt / nhập mật khẩu bất kỳ / vai trò Bộ phận hỗ trợ.
- Quản trị: admin / nhập mật khẩu bất kỳ / vai trò Quản trị viên.
Đây chỉ là chuyển vai trò mô phỏng phía trình duyệt, không phải xác thực an toàn.

4. CAC CHUC NANG DEMO
- UC01: thêm, sửa, khóa/mở khóa tài khoản (localStorage).
- UC02: màn hình đăng nhập, chọn vai trò demo.
- UC03: tra cứu khoản phí KP05, lọc học kỳ.
- UC04.1: chọn khoản phí.
- UC04.2: mô phỏng QR, chọn thanh toán thành công/thất bại.
- UC05.1: tạo yêu cầu hỗ trợ, xem trạng thái và nội dung.
- UC05.2: cán bộ tiếp nhận, phản hồi, đổi trạng thái.
- UC06: lịch sử giao dịch và lọc dữ liệu.
- UC07: xem biên lai, in hoặc lưu PDF qua hộp thoại Print của trình duyệt.
Dữ liệu trình duyệt được lưu trong localStorage. Dùng cùng trình duyệt để xem dữ liệu cập nhật giữa các trang.

5. LUU Y TICH HOP BACKEND
Các chức năng hiện sử dụng JavaScript/localStorage để minh họa. Khi nhóm tích hợp:
- Backend thay luồng demo bằng Servlet/controller và truy vấn DB.
- Thống nhất URL, tên tham số request, tên thuộc tính request/session với Backend.
- Thông tin đăng nhập phải được xác thực phía server; không dùng localStorage làm xác thực thật.
- Số tiền, trạng thái giao dịch, mã giao dịch và biên lai phải lấy từ hệ thống Backend/cổng thanh toán thật.
- QR trong bản này là hình minh họa, không thể chuyển tiền.
- Với Tomcat 9 cần chuyển Jakarta API về javax tương ứng; dự án này định hướng Tomcat 10.1.


BAN FRONTEND CHINH THUC - REFRESH
- Trang index.jsp la trang chu cong thong tin, khong phai muc luc phac thao.
- Cac trang JSP nghiep vu UC01-UC07 dung bo style dung chung moi.
- CSS tach rieng trong assets/css; JS tach rieng trong assets/js.
- Du lieu hien tai la demo localStorage; chua ket noi backend/database va QR chua phat sinh giao dich that.


CAP NHAT SUA LOI VA LUONG NGHIEP VU
- Trang chu la trang cong thong tin cong khai; khong hien thi danh tinh tai khoan khi chua dang nhap.
- Cac trang UC01/UC03-UC07 va UC05 duoc bao ve theo vai tro trong ban demo frontend.
- Tai khoan demo: an.nv / 123456 (Sinh vien); ha.lt / 123456 (Bo phan ho tro); admin / 123456 (Admin).
- UC05: Sinh vien gui yeu cau, chon giao dich lien quan neu co, mo ta noi dung, dinh kem anh bill tuy chon; yeu cau mac dinh Moi gui.
- Nhan vien mo yeu cau se tiep nhan va chuyen Dang xu ly; gui phan hoi se chuyen Da giai quyet. Neu danh dau can sinh vien bo sung thong tin, yeu cau giu Dang xu ly.
- Sinh vien chi xem yeu cau cua minh; Bo phan ho tro xem hang doi chung.
- UC06 chi hien thi giao dich cua tai khoan dang dang nhap; UC07 chi xem/in luu PDF qua chuc nang Print cua trinh duyet va chi voi giao dich thanh cong.
- Cac du lieu va dang nhap hien tai la mo phong bang localStorage de test frontend. Khong phai bao mat thuc va khong ket noi co so du lieu/cong thanh toan that. Backend can thuc hien xac thuc, phan quyen va kiem tra quyen truy cap tren server.


CAP NHAT GIAO DIEN V3
- Da bo khoi thong tin tai khoan thu nghiem tren trang dang nhap.
- Them menu tai khoan o goc phai: Thong tin ca nhan, Ho tro/Quan ly ho tro, Dang xuat.
- Them nut Quay lai o thanh tren; diem quay ve la trang chinh theo vai tro.
- Them trang profile.jsp cho sinh vien cap nhat ho ten, email, so dien thoai.
- Sua hien thi template JavaScript trong JSP de khong in nguyen ${...} ra bang.
- Chuyen font ve Arial/Segoe UI he thong de tranh loi glyph tieng Viet tren may Windows.
- Trang quan tri them/sua/khoa/mo khoa tai khoan trong du lieu demo trinh duyet; tai khoan tao moi co the dung de dang nhap tren cung trinh duyet.
- Da bo nut thanh toan thanh cong/that bai gia lap va bo QR gia. Trang thanh toan hien trang thai cho ket noi; muon phat sinh ma QR, ma giao dich va xac nhan thanh toan that can Backend va thong tin tich hop cong thanh toan.
- Tat ca cac trang JSP khong hien thi ma UC tren giao dien nguoi dung.
- Cac thao tac du lieu van la frontend demo luu trong localStorage, khong thay the CSDL/session/kiem soat quyen tren server.

CAP NHAT GIAO DIEN V4
- Tat ca JSP/JSPF duoc khai bao UTF-8; cac JSPF co pageEncoding=UTF-8 de tranh loi tieng Viet.
- Nut Quay lai duoc dat canh cac thao tac chinh tren tung trang; tren trang Tong quan nut nay nam canh Tra cuu cong no.
- Bo nhan vai tro Sinh vien tren thanh tren; ten va ma tai khoan nam trong nut tai khoan co nen.
- Bo muc Bien lai dien tu rieng trong sidebar. Bien lai duoc mo tu giao dich Thanh cong trong Lich su thanh toan.
- Lich su co 2 giao dich mau (1 thanh cong, 1 that bai) de kiem tra. Du lieu mau duoc danh dau ro va khong phai giao dich that.
- Nut Tai PDF mo hop thoai In cua trinh duyet; chon Save as PDF de luu.
- Day van la frontend demo dung localStorage. Muon dung tren nhieu may va ghi nhan giao dich that can tich hop API/backend va co so du lieu.

CAP NHAT V5 - LUONG UC05 HO TRO / KHIEU NAI
- Hai trang support-student.jsp va support-staff.jsp su dung chung assets/js/support-flow.js.
- Du lieu yeu cau duoc luu chung trong localStorage key ptitSupportTickets_v1.
- Sinh vien gui yeu cau -> trang nhan vien hien thi yeu cau o trang thai Cho tiep nhan.
- Nhan vien phai bam Tiep nhan yeu cau de chuyen sang Dang xu ly va gan nguoi xu ly.
- Nhan vien gui phan hoi, chon Tiep tuc xu ly hoac Da giai quyet.
- Sinh vien xem duoc lich su trao doi va thong tin cap nhat khi quay lai trang / mo tab khac cung trinh duyet.
- Du lieu YC01, YC02 va 3 giao dich that bai duoc tao san theo hai file phac thao UC05_1 va UC05_2.
- Day la frontend demo dung localStorage, chua phai du lieu dong bo qua server/CSDL. Khi co backend, thay lop luu tru localStorage bang API/Servlet va database.

CAP NHAT UC05 - V6
- Ma yeu cau ho tro (YC01, YC02, YC03...) la ma rieng, doc lap voi ma giao dich (GD...). Truong txCode chi dung de lien ket yeu cau voi giao dich neu co.
- Sinh vien co the tao yeu cau khong gan giao dich cu the; bo phan ho tro van nhan duoc trong danh sach.
- Moi yeu cau moi va moi tin nhan bo sung cua sinh vien duoc luu vao localStorage dung chung cho hai vai tro tren cung trinh duyet.
- Mo hai vai tro o hai tab cung trinh duyet de kiem thu dong bo; localStorage khong dong bo giua hai may/trinh duyet khac nhau. Khi ket noi backend can thay bang Servlet/API va co so du lieu.
- Thong tin sinh vien va giao dich tren trang can bo da duoc can cot lai, can trai gia tri va dung cung style card voi trang sinh vien.


V7 UC01: bổ sung lớp sinh hoạt cho tài khoản Sinh viên. Trường mật khẩu chỉ hiển thị khi tạo tài khoản mới; form chỉnh sửa không cho sửa mật khẩu. Dữ liệu demo localStorage được bổ sung className khi tải.

V8 UC01: cho phép Admin chỉnh sửa Mã người dùng/Mã sinh viên. Hệ thống kiểm tra trùng mã và đồng bộ mã mới vào phiên đăng nhập hiện tại cùng các yêu cầu hỗ trợ đã lưu trong localStorage.
\nV9 UC01: form chỉnh sửa theo hành vi phác thảo nhưng giữ giao diện hiện đại. Cho phép sửa mã người dùng, tên đăng nhập, họ tên, vai trò, trạng thái; tài khoản sinh viên có lớp sinh hoạt. Mật khẩu chỉ xuất hiện khi tạo mới.\n
V10: sửa lỗi JSP EL xung đột với JavaScript template literals trong accounts.jsp. Bảng tài khoản được dựng bằng nối chuỗi và event listener; không còn ${...} JavaScript trong script của trang này.

V11: bỏ nút 'Quay lại tra cứu' riêng trên trang choose-payment.jsp; giữ nút 'Quay lại' chung do app.js tạo để quay về trang chính đã đăng nhập.

V12: sửa bộ lọc học kỳ trong history.jsp từ Học kỳ 2 (2025-2026) sang Học kỳ 2 (2026-2027), cập nhật cả giá trị lọc tương ứng.

V13: bỏ mã lớp/mã sinh viên ở cạnh nút quay lại trên trang Tra cứu học phí; bỏ thông báo dữ liệu giao dịch mẫu ở trang Lịch sử; UC05 cho nhập tự do thông tin giao dịch liên quan (không bắt buộc), đính kèm nhiều ảnh minh chứng khi tạo yêu cầu và khi bổ sung. Không đặt giới hạn dung lượng ảnh trong giao diện; dữ liệu ảnh demo được lưu cùng yêu cầu trong localStorage nên dung lượng thực tế phụ thuộc giới hạn lưu trữ của trình duyệt.
