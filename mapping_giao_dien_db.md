# Bảng ánh xạ Trường Giao diện & Cơ sở dữ liệu (Theo từng trang)

Tài liệu tổng hợp chi tiết **các bảng CSDL (`dbo.*`)** và **từng trường dữ liệu** mà mỗi trang giao diện trong hệ thống **Quản lý thanh toán học phí PTIT** sử dụng (đọc / ghi / cập nhật).

---

## 0. Khung giao diện dùng chung (`common/header.jspf`, `common/sidebar.jspf`)
Hiển thị trên tất cả các trang sau khi đăng nhập (dữ liệu đọc từ `sessionScope.currentUser` đã nạp qua `UserDAO`).

| Thành phần giao diện | Bảng CSDL | Cột CSDL | Ghi chú |
|---|---|---|---|
| Tên người dùng góc trên phải (`topUserName`) | `NGUOI_DUNG` | `HO_TEN` | Đọc từ session |
| Mã sinh viên / Vai trò (`topUserCode`, `userAvatar`) | `NGUOI_DUNG` | `MA_NGUOI_DUNG`, `VAI_TRO` | `SV` hiện `MA_NGUOI_DUNG`; `AD` hiện *Quản trị viên*; `CB` hiện *Bộ phận hỗ trợ* |
| Menu điều hướng bên trái (`sidebar.jspf`) | `NGUOI_DUNG` | `VAI_TRO` | Phân menu theo `Admin` / `SinhVien` |

---

## 1. Trang chủ cổng thông tin (`index.jsp`)
- **CSDL sử dụng:** Không truy vấn CSDL (trang giới thiệu tĩnh và điều hướng sang `login.jsp`, `fees.jsp`, `history.jsp`, `support-student.jsp`).

---

## 2. Trang đăng nhập (`login.jsp`)
- **API:** `POST /api/auth/login` (`AuthServlet` -> `UserDAO.findByUsername()`)
- **Bảng CSDL sử dụng:** `NGUOI_DUNG`, `SINH_VIEN`

| Trường trên giao diện | Bảng CSDL | Cột CSDL | Mục đích / Thao tác |
|---|---|---|---|
| Tên đăng nhập (`loginUser`) | `NGUOI_DUNG` | `TEN_DANG_NHAP` | Tìm tài khoản đăng nhập (`LOWER`) |
| Mật khẩu (`loginPassword`) | `NGUOI_DUNG` | `MAT_KHAU_HASH` | Kiểm tra BCrypt qua `PasswordUtil.checkPassword` |
| Kiểm tra khóa tài khoản | `NGUOI_DUNG` | `TRANG_THAI_TAI_KHOAN` | Phải là `HOAT_DONG`; nếu `BI_KHOA` báo lỗi bị khóa |
| Điều hướng trang theo vai trò | `NGUOI_DUNG` | `VAI_TRO` | `Admin` -> `accounts.jsp`, `BoPhanHoTro` -> `support-staff.jsp`, `SinhVien` -> `fees.jsp` |
| Thông tin lưu vào Session | `NGUOI_DUNG`, `SINH_VIEN` | `MA_NGUOI_DUNG`, `HO_TEN`, `EMAIL`, `SO_DIEN_THOAI`, `MA_LOP`, `NGANH_HOC` | Lưu `currentUser` trong `HttpSession` |

---

## 3. Trang Tra cứu học phí — Sinh viên (`fees.jsp`)
- **API:** `GET /api/fees?status=CHUA_THANH_TOAN&term=...` (`FeeServlet` -> `FeeDAO`)
- **Bảng CSDL sử dụng:** `KHOAN_PHAI_THU`, `LOAI_PHI`, `DOT_THU_PHI`, `SINH_VIEN`, `NGUOI_DUNG`

| Trường trên giao diện | Bảng CSDL | Cột CSDL | Mục đích / Thao tác |
|---|---|---|---|
| Tổng nợ cần thanh toán (`feeTotal`) | `KHOAN_PHAI_THU` | `SO_TIEN_PHAI_NOP`, `TRANG_THAI_THANH_TOAN` | `SUM` các khoản `CHUA_THANH_TOAN` của `MA_NGUOI_DUNG` |
| Số khoản chưa thanh toán (`feeCount`) | `KHOAN_PHAI_THU` | `TRANG_THAI_THANH_TOAN` | Đếm số khoản `CHUA_THANH_TOAN` |
| Dropdown Học kỳ / đợt thu (`termFilter`) | `DOT_THU_PHI` | `MA_DOT_THU`, `TEN_DOT_THU`, `NGAY_BAT_DAU` | Lọc theo `MA_DOT_THU`, sắp xếp `NGAY_BAT_DAU DESC` |
| Cột Mã khoản | `KHOAN_PHAI_THU` | `MA_KHOAN_PHAI_THU` | Hiển thị & gắn link `choose-payment.jsp?fee=...` |
| Cột Tên khoản phí (dòng chính & dòng phụ) | `KHOAN_PHAI_THU`, `LOAI_PHI` | `TEN_KHOAN_PHAI_THU`, `TEN_LOAI_PHI` | Tên khoản thu & loại phí |
| Cột Học kỳ / đợt thu | `DOT_THU_PHI` | `TEN_DOT_THU` | Tên đợt thu |
| Cột Hạn nộp | `DOT_THU_PHI` | `HAN_THANH_TOAN` | Hạn thanh toán |
| Cột Số tiền | `KHOAN_PHAI_THU` | `SO_TIEN_PHAI_NOP` | Định dạng VNĐ |
| Cột Trạng thái | `KHOAN_PHAI_THU` | `TRANG_THAI_THANH_TOAN` | Đang lọc `CHUA_THANH_TOAN` (*Chưa thanh toán*) |

---

## 4. Trang Chi tiết khoản thanh toán — Sinh viên (`choose-payment.jsp`)
- **API:** `GET /api/fees/detail?fee=...` (`FeeServlet` -> `FeeDAO.getFeeById()`, `TransactionDAO.getTransactionsByFee()`)
- **Bảng CSDL sử dụng:** `KHOAN_PHAI_THU`, `LOAI_PHI`, `DOT_THU_PHI`, `SINH_VIEN`, `NGUOI_DUNG`, `GIAO_DICH_THANH_TOAN`, `BIEN_LAI` *(left join)*

| Khu vực / Trường trên giao diện | Bảng CSDL | Cột CSDL | Mục đích / Thao tác |
|---|---|---|---|
| Họ và tên (`chooseStudentName`) | `NGUOI_DUNG` | `HO_TEN` | Đọc |
| Mã sinh viên (`chooseStudentCode`) | `KHOAN_PHAI_THU` / `NGUOI_DUNG` | `MA_NGUOI_DUNG` | Đọc |
| Lớp sinh hoạt (`chooseStudentClass`) | `SINH_VIEN` | `MA_LOP` | Đọc |
| Khoa / Ngành (`chooseStudentMajor`) | `SINH_VIEN` | `NGANH_HOC` | Đọc |
| Tên khoản phí (`chooseFeeName`) | `KHOAN_PHAI_THU` | `TEN_KHOAN_PHAI_THU` | Đọc |
| Mã khoản (`chooseFeeCode`) | `KHOAN_PHAI_THU` | `MA_KHOAN_PHAI_THU` | Đọc |
| Loại phí (`chooseFeeType`) | `LOAI_PHI` | `TEN_LOAI_PHI` | Đọc |
| Đợt thu (`chooseFeeTerm`) | `DOT_THU_PHI` | `TEN_DOT_THU` | Đọc |
| Hạn thanh toán (`chooseFeeDue`) | `DOT_THU_PHI` | `HAN_THANH_TOAN` | Đọc |
| Trạng thái khoản phí (`chooseFeeStatus`) | `KHOAN_PHAI_THU` | `TRANG_THAI_THANH_TOAN` | `DA_THANH_TOAN` / `CHUA_THANH_TOAN` |
| Số tiền phải nộp / Tổng tiền | `KHOAN_PHAI_THU` | `SO_TIEN_PHAI_NOP` | Đọc |
| Số lần thanh toán (`chooseTxCount`) | `GIAO_DICH_THANH_TOAN` | `MA_KHOAN_PHAI_THU` | Đếm số dòng giao dịch |
| Danh sách các lần giao dịch (`chooseTxList`) | `GIAO_DICH_THANH_TOAN` | `MA_GIAO_DICH`, `THOI_GIAN_GIAO_DICH`, `TRANG_THAI_GIAO_DICH` | Hiển thị `Lần X · Mã GD`, thời gian, lý do, trạng thái (`THANH_CONG`, `THAT_BAI`, `DA_HUY`); nút *Xem biên lai* dùng `MA_GIAO_DICH` |

---

## 5. Trang Cổng thanh toán VietQR — Sinh viên (`payment-gateway.jsp`)
- **API:**
  - `GET /api/fees/detail?fee=...` (`FeeServlet`)
  - `POST /api/payment/confirm` (`PaymentServlet` -> `TransactionDAO.processPayment()`)
  - `POST /api/payment/cancel` (`PaymentServlet` -> `TransactionDAO.cancelPayment()`)
- **Bảng CSDL sử dụng:** `KHOAN_PHAI_THU`, `SINH_VIEN`, `NGUOI_DUNG`, `GIAO_DICH_THANH_TOAN`, `BIEN_LAI`

| Trường trên giao diện / Thao tác | Bảng CSDL | Cột CSDL | Mục đích / Thao tác |
|---|---|---|---|
| Ngân hàng / Số TK / Chủ TK | *(Cố định trên giao diện)* | — | Vietcombank / `012345678999` / PTIT |
| Họ và tên sinh viên (`gatewayStudentName`) | `NGUOI_DUNG` | `HO_TEN` | Đọc |
| Mã sinh viên (`gatewayStudentCode`) | `KHOAN_PHAI_THU` | `MA_NGUOI_DUNG` | Đọc |
| Khoản thu (`gatewayFeeName`) | `KHOAN_PHAI_THU` | `TEN_KHOAN_PHAI_THU` | Đọc |
| Mã giao dịch khởi tạo (`gatewayTransactionCode`) | `GIAO_DICH_THANH_TOAN` | `MA_GIAO_DICH` | Tự sinh `GDyyyyMMddHHmmss` khi mở trang, ghi xuống DB khi bấm xác nhận/thất bại/hủy |
| Số tiền thanh toán (`gatewayAmount`) | `KHOAN_PHAI_THU` | `SO_TIEN_PHAI_NOP` | Đọc |
| Bấm **Xác nhận thanh toán thành công** | `GIAO_DICH_THANH_TOAN` | `MA_GIAO_DICH`, `MA_KHOAN_PHAI_THU`, `THOI_GIAN_GIAO_DICH`, `TRANG_THAI_GIAO_DICH`, `MA_GIAO_DICH_CONG_TT` | **INSERT** giao dịch với `TRANG_THAI_GIAO_DICH = 'THANH_CONG'` |
| *(Cùng transaction khi thành công)* | `KHOAN_PHAI_THU` | `TRANG_THAI_THANH_TOAN` | **UPDATE** thành `'DA_THANH_TOAN'` |
| *(Cùng transaction khi thành công)* | `BIEN_LAI` | `MA_BIEN_LAI`, `MA_GIAO_DICH`, `SO_BIEN_LAI`, `NGAY_PHAT_HANH`, `DUONG_DAN_TEP_BIEN_LAI` | **INSERT** biên lai mới (`BLxxx`, `BL-2026-xxxx`) |
| Bấm **Mô phỏng thanh toán thất bại** | `GIAO_DICH_THANH_TOAN` | `MA_GIAO_DICH`, `MA_KHOAN_PHAI_THU`, `THOI_GIAN_GIAO_DICH`, `TRANG_THAI_GIAO_DICH`, `MA_GIAO_DICH_CONG_TT` | **INSERT** giao dịch với `TRANG_THAI_GIAO_DICH = 'THAT_BAI'` |
| Bấm **Hủy bỏ** | `GIAO_DICH_THANH_TOAN` | `MA_GIAO_DICH`, `MA_KHOAN_PHAI_THU`, `THOI_GIAN_GIAO_DICH`, `TRANG_THAI_GIAO_DICH`, `MA_GIAO_DICH_CONG_TT` | **INSERT** giao dịch với `TRANG_THAI_GIAO_DICH = 'DA_HUY'` |

---

## 6. Trang Lịch sử & Biên lai — Sinh viên (`history.jsp`)
- **API:** `GET /api/fees/periods` (`FeeServlet`) và `GET /api/history?term=...` (`HistoryServlet` -> `TransactionDAO.getTransactionsByStudent()`)
- **Bảng CSDL sử dụng:** `DOT_THU_PHI`, `GIAO_DICH_THANH_TOAN`, `KHOAN_PHAI_THU`, `NGUOI_DUNG`, `BIEN_LAI` *(left join)*

| Trường trên giao diện | Bảng CSDL | Cột CSDL | Mục đích / Thao tác |
|---|---|---|---|
| Dropdown Học kỳ / đợt thu (`historyFilter`) | `DOT_THU_PHI` | `MA_DOT_THU`, `TEN_DOT_THU`, `NGAY_BAT_DAU` | Lọc giao dịch theo đợt thu |
| Số lượng (`historyCount`) | `GIAO_DICH_THANH_TOAN` | — | Đếm danh sách trả về (mặc định lọc `TRANG_THAI_GIAO_DICH = 'THANH_CONG'`) |
| Cột Mã giao dịch | `GIAO_DICH_THANH_TOAN` | `MA_GIAO_DICH` | Đọc & gắn link `receipt.jsp?txCode=...` |
| Cột Tên khoản thu (dòng chính & phụ) | `KHOAN_PHAI_THU`, `DOT_THU_PHI` | `TEN_KHOAN_PHAI_THU`, `TEN_DOT_THU` | Đọc |
| Cột Thời gian | `GIAO_DICH_THANH_TOAN` | `THOI_GIAN_GIAO_DICH` | Đọc |
| Cột Phương thức | *(Cố định)* | — | Backend gán cứng `"VietQR"` |
| Cột Số tiền | `KHOAN_PHAI_THU` | `SO_TIEN_PHAI_NOP` | Đọc |
| Cột Trạng thái | `GIAO_DICH_THANH_TOAN` | `TRANG_THAI_GIAO_DICH` | `THANH_CONG` (*Thành công*) |

---

## 7. Trang Biên lai điện tử — Sinh viên (`receipt.jsp`)
- **API:** `GET /api/receipt?txCode=...` hoặc `?receiptNo=...` (`HistoryServlet` -> `ReceiptDAO`)
- **Bảng CSDL sử dụng:** `BIEN_LAI`, `GIAO_DICH_THANH_TOAN`, `KHOAN_PHAI_THU`, `DOT_THU_PHI`, `SINH_VIEN`, `NGUOI_DUNG`

| Trường trên giao diện | Bảng CSDL | Cột CSDL | Ghi chú |
|---|---|---|---|
| Tên đợt thu học phí (`rTerm`) | `DOT_THU_PHI` | `TEN_DOT_THU` | Đọc |
| Thời gian thanh toán (`rTime`) | `GIAO_DICH_THANH_TOAN` | `THOI_GIAN_GIAO_DICH` | Đọc |
| Số biên lai (`rNumber`) | `BIEN_LAI` | `SO_BIEN_LAI` | Đọc & dùng đặt tên file PDF khi tải |
| Họ và tên người nộp (`rStudentName`) | `NGUOI_DUNG` | `HO_TEN` | Đọc |
| Mã số sinh viên (`rStudentCode`) | `NGUOI_DUNG` | `MA_NGUOI_DUNG` | Đọc |
| Lớp sinh hoạt (`rStudentClass`) | `SINH_VIEN` | `MA_LOP` | Đọc |
| Ngành học (`rStudentMajor`) | `SINH_VIEN` | `NGANH_HOC` | Đọc |
| Email liên hệ (`rStudentEmail`) | `NGUOI_DUNG` | `EMAIL` | Đọc |
| Số điện thoại (`rStudentPhone`) | `NGUOI_DUNG` | `SO_DIEN_THOAI` | Đọc |
| Mã giao dịch (`rCode`) | `BIEN_LAI` / `GIAO_DICH_THANH_TOAN` | `MA_GIAO_DICH` | Đọc |
| Tên khoản thu đã thanh toán (`rFee`) | `KHOAN_PHAI_THU` | `TEN_KHOAN_PHAI_THU` | Đọc |
| Phương thức thanh toán (`rMethod`) | *(Cố định)* | — | `"VietQR"` |
| Tổng tiền đã nộp (`rAmount`) | `KHOAN_PHAI_THU` | `SO_TIEN_PHAI_NOP` | Đọc |
| Mã tra cứu (`rLookupCode`) | `BIEN_LAI` | `SO_BIEN_LAI` | Sinh từ `"TRC-" + SO_BIEN_LAI.replace("-", "")` |

---

## 8. Trang Hỗ trợ & khiếu nại — Sinh viên (`support-student.jsp` + `support-flow.js`)
- **API:**
  - `GET /api/support/student`
  - `POST /api/support/create`
  - `POST /api/support/supplement`
  - `GET /storage/bills/*` (`BillStorageServlet`)
- **Bảng CSDL sử dụng:** `GIAO_DICH_THANH_TOAN`, `KHOAN_PHAI_THU`, `DOT_THU_PHI`, `NGUOI_DUNG`, `SINH_VIEN`, `BIEN_LAI`, `YEU_CAU_HO_TRO`

| Khu vực / Trường trên giao diện | Bảng CSDL | Cột CSDL | Mục đích / Thao tác |
|---|---|---|---|
| **Tab Giao dịch thất bại** (Mã GD, thời gian, tên khoản, số tiền) | `GIAO_DICH_THANH_TOAN`, `KHOAN_PHAI_THU` | `MA_GIAO_DICH`, `THOI_GIAN_GIAO_DICH`, `TRANG_THAI_GIAO_DICH`, `TEN_KHOAN_PHAI_THU`, `SO_TIEN_PHAI_NOP` | Lọc `WHERE k.MA_NGUOI_DUNG = ? AND gd.TRANG_THAI_GIAO_DICH = 'THAT_BAI'` |
| Trạng thái liên kết yêu cầu trên từng GD thất bại | `YEU_CAU_HO_TRO` | `MA_GIAO_DICH`, `NOI_DUNG_YEU_CAU`, `TRANG_THAI_YEU_CAU` | Đối chiếu theo khóa ngoại `MA_GIAO_DICH` (kèm fallback theo nội dung) |
| **Tab Yêu cầu của tôi** (Mã YC, Nội dung, Thời gian gửi, Người xử lý, Trạng thái) | `YEU_CAU_HO_TRO`, `NGUOI_DUNG` | `MA_YEU_CAU_HO_TRO`, `NOI_DUNG_YEU_CAU`, `THOI_GIAN_GUI_YEU_CAU`, `TRANG_THAI_YEU_CAU`, `PHAN_HOI_HO_TRO`, `HO_TEN` | Tên cán bộ xử lý tách từ tiền tố `[MA_CAN_BO]` trong `PHAN_HOI_HO_TRO` rồi tra bảng `NGUOI_DUNG` |
| **Modal Gửi yêu cầu hỗ trợ** (`supportTxDisplay`, `supportSubject`, `supportMessage`, `supportAttachments`) | `YEU_CAU_HO_TRO`, `GIAO_DICH_THANH_TOAN` | `MA_YEU_CAU_HO_TRO`, `MA_NGUOI_DUNG`, `MA_GIAO_DICH`, `NOI_DUNG_YEU_CAU`, `DUONG_DAN_ANH_BILL`, `THOI_GIAN_GUI_YEU_CAU`, `TRANG_THAI_YEU_CAU` | **INSERT** yêu cầu mới (`CHO_TIEP_NHAN`); `MA_GIAO_DICH` (FK `NULL`able tới `GIAO_DICH_THANH_TOAN`) lưu mã GD nếu tồn tại trong DB; ảnh lưu ra ổ đĩa và ghi đường dẫn `storage/bills/...` vào `DUONG_DAN_ANH_BILL` |
| **Modal Chi tiết yêu cầu & Bổ sung thông tin** (`studentTxCard`, `studentMessageThread`, `studentSupplement`, `supplementAttachments`) | `YEU_CAU_HO_TRO`, `NGUOI_DUNG` | `MA_GIAO_DICH`, `NOI_DUNG_YEU_CAU`, `DUONG_DAN_ANH_BILL`, `PHAN_HOI_HO_TRO`, `THOI_GIAN_PHAN_HOI`, `TRANG_THAI_YEU_CAU`, `HO_TEN` | Đọc giao dịch liên quan (`MA_GIAO_DICH`), hội thoại + **UPDATE** nối thêm nội dung vào `NOI_DUNG_YEU_CAU` và thêm đường dẫn ảnh vào `DUONG_DAN_ANH_BILL` |

---

## 9. Trang Tiếp nhận yêu cầu hỗ trợ — Bộ phận hỗ trợ (`support-staff.jsp` + `support-flow.js`)
- **API:**
  - `GET /api/support/staff?filter=...`
  - `GET /api/support/detail?id=...`
  - `POST /api/support/reply`
  - `GET /storage/bills/*`
- **Bảng CSDL sử dụng:** `YEU_CAU_HO_TRO`, `SINH_VIEN`, `NGUOI_DUNG`

| Khu vực / Trường trên giao diện | Bảng CSDL | Cột CSDL | Mục đích / Thao tác |
|---|---|---|---|
| 4 ô thống kê / tab lọc (`Tất cả`, `Chờ tiếp nhận`, `Đang xử lý`, `Đã giải quyết`) | `YEU_CAU_HO_TRO` | `TRANG_THAI_YEU_CAU`, `PHAN_HOI_HO_TRO` | `Đang xử lý` & `Đã giải quyết` lọc theo cán bộ đang đăng nhập qua tiền tố `[MA_NGUOI_DUNG]` trong `PHAN_HOI_HO_TRO` |
| Danh sách yêu cầu bên trái | `YEU_CAU_HO_TRO`, `NGUOI_DUNG` | `MA_YEU_CAU_HO_TRO`, `NOI_DUNG_YEU_CAU`, `TRANG_THAI_YEU_CAU`, `THOI_GIAN_GUI_YEU_CAU`, `MA_NGUOI_DUNG`, `HO_TEN` | Đọc |
| Khung thông tin sinh viên bên phải (Họ tên, MSV, Lớp, Email, SĐT) | `NGUOI_DUNG`, `SINH_VIEN` | `HO_TEN`, `MA_NGUOI_DUNG`, `MA_LOP`, `EMAIL`, `SO_DIEN_THOAI` | Đọc |
| Khung trao đổi & ảnh minh chứng | `YEU_CAU_HO_TRO`, `NGUOI_DUNG` | `NOI_DUNG_YEU_CAU`, `DUONG_DAN_ANH_BILL`, `THOI_GIAN_GUI_YEU_CAU`, `PHAN_HOI_HO_TRO`, `THOI_GIAN_PHAN_HOI`, `HO_TEN` | Đọc & tách tiền tố cán bộ để hiển thị nội dung sạch |
| Nút **Tiếp nhận yêu cầu** / **Gửi phản hồi** (`staffReplyText`, `staffNextStatus`) | `YEU_CAU_HO_TRO` | `TRANG_THAI_YEU_CAU`, `PHAN_HOI_HO_TRO`, `THOI_GIAN_PHAN_HOI` | **UPDATE** trạng thái (`DANG_XU_LY` / `DA_GIAI_QUYET`) và lưu `[MA_CAN_BO]\n<nội dung>` vào `PHAN_HOI_HO_TRO` |

---

## 10. Trang Quản lý tài khoản — Admin (`accounts.jsp`)
- **API:**
  - `GET /api/admin/accounts`
  - `POST /api/admin/account/save`
  - `POST /api/admin/account/toggle-status`
- **Bảng CSDL sử dụng:** `NGUOI_DUNG`, `SINH_VIEN` *(left join)*

| Khu vực / Trường trên giao diện | Bảng CSDL | Cột CSDL | Mục đích / Thao tác |
|---|---|---|---|
| Tìm kiếm (`accountSearch`) & lọc vai trò (`roleFilter`) | `NGUOI_DUNG` | `MA_NGUOI_DUNG`, `TEN_DANG_NHAP`, `HO_TEN`, `EMAIL`, `SO_DIEN_THOAI`, `VAI_TRO` | Lọc phía client trên danh sách lấy từ DB (ẩn tài khoản `Admin`) |
| Bảng danh sách người dùng (`accountRows`) | `NGUOI_DUNG` | `MA_NGUOI_DUNG`, `HO_TEN`, `VAI_TRO`, `TRANG_THAI_TAI_KHOAN` | Hiển thị Mã, Họ tên, Vai trò (*Bộ phận hỗ trợ* / *Sinh viên*), Trạng thái (*Hoạt động* / *Bị khóa*) |
| Nút **Khóa / Mở khóa** | `NGUOI_DUNG` | `TRANG_THAI_TAI_KHOAN` | **UPDATE** qua lại giữa `'HOAT_DONG'` và `'BI_KHOA'` (chặn khóa `Admin`) |
| Modal **Xem** chi tiết tài khoản | `NGUOI_DUNG`, `SINH_VIEN` | `MA_NGUOI_DUNG`, `TEN_DANG_NHAP`, `HO_TEN`, `EMAIL`, `SO_DIEN_THOAI`, `VAI_TRO`, `MA_LOP`, `NGANH_HOC` | Đọc (`MA_LOP`, `NGANH_HOC` chỉ hiện với `SinhVien`) |
| Modal **Thêm nhân viên hỗ trợ** (`accountId`, `accountUsername`, `accountPassword`, `accountName`, `accountEmail`, `accountPhone`) | `NGUOI_DUNG` | `MA_NGUOI_DUNG`, `TEN_DANG_NHAP`, `MAT_KHAU_HASH`, `HO_TEN`, `EMAIL`, `SO_DIEN_THOAI`, `VAI_TRO`, `TRANG_THAI_TAI_KHOAN` | **INSERT** nhân viên mới (`VAI_TRO = 'BoPhanHoTro'`, `TRANG_THAI_TAI_KHOAN = 'HOAT_DONG'`, mật khẩu mặc định `123456` mã hóa BCrypt) |

---

*(Ghi chú: File `dashboard.jsp` hiện được `AuthFilter` chuyển hướng thẳng sang `fees.jsp` nên không còn sử dụng trực tiếp trên luồng chạy thực tế.)*

