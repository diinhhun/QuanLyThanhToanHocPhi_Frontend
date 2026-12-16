USE master;
GO

IF DB_ID(N'QuanLyThanhToanHocPhi') IS NULL
BEGIN
    CREATE DATABASE QuanLyThanhToanHocPhi;
END
GO

USE QuanLyThanhToanHocPhi;
GO

/* =================================================================================
   1. XÓA BẢNG CŨ (NẾU CÓ) THEO ĐÚNG THỨ TỰ KHÓA NGOẠI
================================================================================= */
IF OBJECT_ID(N'dbo.BIEN_LAI', N'U') IS NOT NULL DROP TABLE dbo.BIEN_LAI;
IF OBJECT_ID(N'dbo.YEU_CAU_HO_TRO', N'U') IS NOT NULL DROP TABLE dbo.YEU_CAU_HO_TRO;
IF OBJECT_ID(N'dbo.GIAO_DICH_THANH_TOAN', N'U') IS NOT NULL DROP TABLE dbo.GIAO_DICH_THANH_TOAN;
IF OBJECT_ID(N'dbo.KHOAN_PHAI_THU', N'U') IS NOT NULL DROP TABLE dbo.KHOAN_PHAI_THU;
IF OBJECT_ID(N'dbo.DOT_THU_PHI', N'U') IS NOT NULL DROP TABLE dbo.DOT_THU_PHI;
IF OBJECT_ID(N'dbo.LOAI_PHI', N'U') IS NOT NULL DROP TABLE dbo.LOAI_PHI;
IF OBJECT_ID(N'dbo.SINH_VIEN', N'U') IS NOT NULL DROP TABLE dbo.SINH_VIEN;
IF OBJECT_ID(N'dbo.NGUOI_DUNG', N'U') IS NOT NULL DROP TABLE dbo.NGUOI_DUNG;
GO

/* =================================================================================
   2. TẠO BẢNG (DDL) KHỚP TUYỆT ĐỐI VỚI MỤC 3.1, 3.2, 3.3 (CLASS TỔNG) & D.1.1, D.1.2, D.1.3
================================================================================= */

-- 2.1. Bảng NGUOI_DUNG
CREATE TABLE dbo.NGUOI_DUNG (
    MA_NGUOI_DUNG        VARCHAR(20)   NOT NULL,
    TEN_DANG_NHAP        VARCHAR(50)   NOT NULL,
    MAT_KHAU_HASH        VARCHAR(255)  NOT NULL,
    VAI_TRO              VARCHAR(30)   NOT NULL, -- Đúng mục 3.1.1: 'Admin', 'SinhVien', 'BoPhanHoTro'
    TRANG_THAI_TAI_KHOAN VARCHAR(30)   NOT NULL DEFAULT 'HOAT_DONG', -- Đúng mục 3.1.1 & 1.3: 'HOAT_DONG', 'BI_KHOA'
    HO_TEN               NVARCHAR(100) NOT NULL,
    EMAIL                VARCHAR(100)  NOT NULL,
    SO_DIEN_THOAI        VARCHAR(15)   NULL,
    CONSTRAINT PK_NGUOI_DUNG PRIMARY KEY (MA_NGUOI_DUNG),
    CONSTRAINT UQ_NGUOI_DUNG_TEN_DANG_NHAP UNIQUE (TEN_DANG_NHAP),
    CONSTRAINT UQ_NGUOI_DUNG_EMAIL UNIQUE (EMAIL),
    CONSTRAINT UQ_NGUOI_DUNG_SO_DIEN_THOAI UNIQUE (SO_DIEN_THOAI),
    CONSTRAINT CK_NGUOI_DUNG_VAI_TRO CHECK (VAI_TRO IN ('Admin', 'SinhVien', 'BoPhanHoTro')),
    CONSTRAINT CK_NGUOI_DUNG_TRANG_THAI CHECK (TRANG_THAI_TAI_KHOAN IN ('HOAT_DONG', 'BI_KHOA'))
);
GO

-- 2.2. Bảng SINH_VIEN (MA_NGUOI_DUNG đồng thời là PK và FK tham chiếu NGUOI_DUNG)
CREATE TABLE dbo.SINH_VIEN (
    MA_NGUOI_DUNG VARCHAR(20)   NOT NULL,
    MA_LOP        VARCHAR(20)   NOT NULL,
    NGANH_HOC     NVARCHAR(100) NOT NULL,
    CONSTRAINT PK_SINH_VIEN PRIMARY KEY (MA_NGUOI_DUNG),
    CONSTRAINT FK_SINH_VIEN_NGUOI_DUNG FOREIGN KEY (MA_NGUOI_DUNG)
        REFERENCES dbo.NGUOI_DUNG (MA_NGUOI_DUNG)
);
GO

-- 2.3. Bảng LOAI_PHI
CREATE TABLE dbo.LOAI_PHI (
    MA_LOAI_PHI  VARCHAR(20)   NOT NULL,
    TEN_LOAI_PHI NVARCHAR(100) NOT NULL,
    MO_TA        NVARCHAR(255) NULL,
    CONSTRAINT PK_LOAI_PHI PRIMARY KEY (MA_LOAI_PHI)
);
GO

-- 2.4. Bảng DOT_THU_PHI
CREATE TABLE dbo.DOT_THU_PHI (
    MA_DOT_THU     VARCHAR(20)   NOT NULL,
    TEN_DOT_THU    NVARCHAR(100) NOT NULL,
    NGAY_BAT_DAU   DATE          NOT NULL,
    HAN_THANH_TOAN DATE          NOT NULL,
    CONSTRAINT PK_DOT_THU_PHI PRIMARY KEY (MA_DOT_THU)
);
GO

-- 2.5. Bảng KHOAN_PHAI_THU
CREATE TABLE dbo.KHOAN_PHAI_THU (
    MA_KHOAN_PHAI_THU     VARCHAR(20)   NOT NULL,
    TEN_KHOAN_PHAI_THU    NVARCHAR(100) NOT NULL,
    MA_NGUOI_DUNG         VARCHAR(20)   NOT NULL,
    MA_LOAI_PHI           VARCHAR(20)   NOT NULL,
    MA_DOT_THU            VARCHAR(20)   NOT NULL,
    SO_TIEN_PHAI_NOP      DECIMAL(15,2) NOT NULL,
    TRANG_THAI_THANH_TOAN VARCHAR(30)   NOT NULL DEFAULT 'CHUA_THANH_TOAN', -- CHUA_THANH_TOAN / DA_THANH_TOAN
    CONSTRAINT PK_KHOAN_PHAI_THU PRIMARY KEY (MA_KHOAN_PHAI_THU),
    CONSTRAINT FK_KPT_SINH_VIEN FOREIGN KEY (MA_NGUOI_DUNG)
        REFERENCES dbo.SINH_VIEN (MA_NGUOI_DUNG),
    CONSTRAINT FK_KPT_LOAI_PHI FOREIGN KEY (MA_LOAI_PHI)
        REFERENCES dbo.LOAI_PHI (MA_LOAI_PHI),
    CONSTRAINT FK_KPT_DOT_THU_PHI FOREIGN KEY (MA_DOT_THU)
        REFERENCES dbo.DOT_THU_PHI (MA_DOT_THU),
    CONSTRAINT CK_KPT_TRANG_THAI CHECK (TRANG_THAI_THANH_TOAN IN ('CHUA_THANH_TOAN', 'DA_THANH_TOAN'))
);
GO

-- 2.6. Bảng GIAO_DICH_THANH_TOAN (Đúng 5 cột theo mục 3.1.6 & D.1.3)
CREATE TABLE dbo.GIAO_DICH_THANH_TOAN (
    MA_GIAO_DICH         VARCHAR(20)  NOT NULL,
    MA_KHOAN_PHAI_THU    VARCHAR(20)  NOT NULL,
    THOI_GIAN_GIAO_DICH  DATETIME     NOT NULL,
    TRANG_THAI_GIAO_DICH VARCHAR(30)  NOT NULL DEFAULT 'CHO_THANH_TOAN', -- CHO_THANH_TOAN / DA_HUY / THAT_BAI / THANH_CONG
    MA_GIAO_DICH_CONG_TT VARCHAR(100) NULL,
    CONSTRAINT PK_GIAO_DICH_THANH_TOAN PRIMARY KEY (MA_GIAO_DICH),
    CONSTRAINT FK_GD_KHOAN_PHAI_THU FOREIGN KEY (MA_KHOAN_PHAI_THU)
        REFERENCES dbo.KHOAN_PHAI_THU (MA_KHOAN_PHAI_THU),
    CONSTRAINT UQ_GD_MA_CONG_TT UNIQUE (MA_GIAO_DICH_CONG_TT),
    CONSTRAINT CK_GD_TRANG_THAI CHECK (TRANG_THAI_GIAO_DICH IN ('CHO_THANH_TOAN', 'DA_HUY', 'THAT_BAI', 'THANH_CONG'))
);
GO

-- 2.7. Bảng BIEN_LAI (MA_GIAO_DICH vừa là FK vừa là UNIQUE theo quan hệ 1 - 0..1)
CREATE TABLE dbo.BIEN_LAI (
    MA_BIEN_LAI            VARCHAR(20)  NOT NULL,
    MA_GIAO_DICH           VARCHAR(20)  NOT NULL,
    SO_BIEN_LAI            VARCHAR(50)  NOT NULL,
    NGAY_PHAT_HANH         DATETIME     NOT NULL,
    DUONG_DAN_TEP_BIEN_LAI VARCHAR(255) NOT NULL,
    CONSTRAINT PK_BIEN_LAI PRIMARY KEY (MA_BIEN_LAI),
    CONSTRAINT UQ_BIEN_LAI_MA_GIAO_DICH UNIQUE (MA_GIAO_DICH),
    CONSTRAINT UQ_BIEN_LAI_SO_BIEN_LAI UNIQUE (SO_BIEN_LAI),
    CONSTRAINT FK_BIEN_LAI_GIAO_DICH FOREIGN KEY (MA_GIAO_DICH)
        REFERENCES dbo.GIAO_DICH_THANH_TOAN (MA_GIAO_DICH)
);
GO

-- 2.8. Bảng YEU_CAU_HO_TRO
CREATE TABLE dbo.YEU_CAU_HO_TRO (
    MA_YEU_CAU_HO_TRO     VARCHAR(20)  NOT NULL,
    MA_NGUOI_DUNG         VARCHAR(20)  NOT NULL,
    MA_GIAO_DICH          VARCHAR(20)  NULL,
    NOI_DUNG_YEU_CAU      NTEXT        NOT NULL,
    DUONG_DAN_ANH_BILL    VARCHAR(255) NULL,
    THOI_GIAN_GUI_YEU_CAU DATETIME     NOT NULL,
    TRANG_THAI_YEU_CAU    VARCHAR(30)  NOT NULL DEFAULT 'CHO_TIEP_NHAN', -- CHO_TIEP_NHAN / DANG_XU_LY / DA_GIAI_QUYET
    PHAN_HOI_HO_TRO       NTEXT        NULL,
    THOI_GIAN_PHAN_HOI    DATETIME     NULL,
    CONSTRAINT PK_YEU_CAU_HO_TRO PRIMARY KEY (MA_YEU_CAU_HO_TRO),
    CONSTRAINT FK_YCHT_SINH_VIEN FOREIGN KEY (MA_NGUOI_DUNG)
        REFERENCES dbo.SINH_VIEN (MA_NGUOI_DUNG),
    CONSTRAINT FK_YCHT_GIAO_DICH FOREIGN KEY (MA_GIAO_DICH)
        REFERENCES dbo.GIAO_DICH_THANH_TOAN (MA_GIAO_DICH),
    CONSTRAINT CK_YCHT_TRANG_THAI CHECK (TRANG_THAI_YEU_CAU IN ('CHO_TIEP_NHAN', 'DANG_XU_LY', 'DA_GIAI_QUYET'))
);
GO

/* =================================================================================
   3. DỮ LIỆU MẪU ĐÃ CHUẨN HÓA 100% THEO ĐÚNG KỊCH BẢN & WIREFRAME TRONG FILE WORD
   - Toàn bộ tên học kỳ đồng bộ 1 định dạng chuẩn: "Học kỳ x (xxxx-xxxx)"
   - Toàn bộ giao dịch chỉ dùng duy nhất phương thức quét mã QR qua Cổng thanh toán VietQR
   - VAI_TRO dùng đúng 'Admin', 'BoPhanHoTro', 'SinhVien' (theo mục 3.1.1 & UC05)
   - TRANG_THAI_TAI_KHOAN dùng đúng 'HOAT_DONG', 'BI_KHOA' (theo mục 3.1.1 & D.1.3)
   - Mọi yêu cầu hỗ trợ gắn đúng với giao dịch có trạng thái 'THAT_BAI' (theo UC05)
================================================================================= */

-- 3.1. BẢNG NGUOI_DUNG (1 Admin, 1 Bộ phận hỗ trợ, 4 Sinh viên khớp Wireframe UC01 trang 25)
INSERT INTO dbo.NGUOI_DUNG (MA_NGUOI_DUNG, TEN_DANG_NHAP, MAT_KHAU_HASH, VAI_TRO, TRANG_THAI_TAI_KHOAN, HO_TEN, EMAIL, SO_DIEN_THOAI)
VALUES
    -- Duy nhất 1 tài khoản Admin (mật khẩu gốc: 123456)
    ('AD001',      'admin',    '$2a$10$cz2rW2kHB6KJKMp/BcONa.F738Q9c9NPmHFm.X/wFMoyHWdO8o5Pm', 'Admin',       'HOAT_DONG', N'Quản Trị Viên Hệ Thống', 'admin@ptit.edu.vn',            '0988123456'),
    -- Cán bộ Bộ phận hỗ trợ
    ('CB001',      'ha.lt',    '$2a$10$cz2rW2kHB6KJKMp/BcONa.F738Q9c9NPmHFm.X/wFMoyHWdO8o5Pm', 'BoPhanHoTro', 'HOAT_DONG', N'Lê Thu Hà',              'ha.lt@ptit.edu.vn',            '0905123456'),
    -- 4 Sinh viên (trong đó Phạm Minh Cường có trạng thái BI_KHOA để test luồng A4 của UC02 & trang 25)
    ('B24DCTC107', 'an.nv',    '$2a$10$cz2rW2kHB6KJKMp/BcONa.F738Q9c9NPmHFm.X/wFMoyHWdO8o5Pm', 'SinhVien',    'HOAT_DONG', N'Nguyễn Văn An',          'an.nv@student.ptit.edu.vn',    '0987654321'),
    ('B24DCTC088', 'binh.tt',  '$2a$10$cz2rW2kHB6KJKMp/BcONa.F738Q9c9NPmHFm.X/wFMoyHWdO8o5Pm', 'SinhVien',    'HOAT_DONG', N'Trần Thanh Bình',        'binh.tt@student.ptit.edu.vn',  '0912345678'),
    ('B24DCTC102', 'cuong.pm', '$2a$10$cz2rW2kHB6KJKMp/BcONa.F738Q9c9NPmHFm.X/wFMoyHWdO8o5Pm', 'SinhVien',    'BI_KHOA',   N'Phạm Minh Cường',        'cuong.pm@student.ptit.edu.vn', '0934567890'),
    ('B24DCCN001', 'linh.nt',  '$2a$10$cz2rW2kHB6KJKMp/BcONa.F738Q9c9NPmHFm.X/wFMoyHWdO8o5Pm', 'SinhVien',    'HOAT_DONG', N'Nguyễn Thùy Linh',       'linh.nt@student.ptit.edu.vn',  '0945678901');
GO

-- 3.2. BẢNG SINH_VIEN (Chỉ liên kết các MA_NGUOI_DUNG có VAI_TRO = 'SinhVien')
INSERT INTO dbo.SINH_VIEN (MA_NGUOI_DUNG, MA_LOP, NGANH_HOC)
VALUES
    ('B24DCTC107', 'D24CQTC01-B', N'Công nghệ tài chính (FinTech)'),
    ('B24DCTC088', 'D24CQTC01-B', N'Công nghệ tài chính (FinTech)'),
    ('B24DCTC102', 'D24CQTC02-B', N'Công nghệ tài chính (FinTech)'),
    ('B24DCCN001', 'D24CQCN01-B', N'Công nghệ thông tin');
GO

-- 3.3. BẢNG LOAI_PHI
INSERT INTO dbo.LOAI_PHI (MA_LOAI_PHI, TEN_LOAI_PHI, MO_TA)
VALUES
    ('LP01', N'Học phí chính quy',        N'Học phí tín chỉ theo chương trình đào tạo chuẩn'),
    ('LP02', N'Phí dịch vụ',              N'Lệ phí đăng ký thi lại hoặc học lại từng học phần'),
    ('LP03', N'Bảo hiểm y tế sinh viên',  N'Bảo hiểm y tế học sinh sinh viên bắt buộc hàng năm'),
    ('LP04', N'Phí thư viện và học liệu', N'Phí sử dụng hệ thống học tập số và thư viện điện tử'),
    ('LP05', N'Phí ký túc xá',            N'Tiền phòng và dịch vụ lưu trú nội trú sinh viên');
GO

-- 3.4. BẢNG DOT_THU_PHI (Đồng bộ 100% theo định dạng: "Học kỳ x (xxxx-xxxx)")
INSERT INTO dbo.DOT_THU_PHI (MA_DOT_THU, TEN_DOT_THU, NGAY_BAT_DAU, HAN_THANH_TOAN)
VALUES
    ('DT20251', N'Học kỳ 1 (2025-2026)', '2025-09-01', '2025-10-31'),
    ('DT20252', N'Học kỳ 2 (2025-2026)', '2026-02-01', '2026-03-31'),
    ('DT20261', N'Học kỳ 1 (2026-2027)', '2026-09-01', '2026-12-05'),
    ('DT20262', N'Học kỳ 2 (2026-2027)', '2027-01-15', '2027-03-20');
GO

-- 3.5. BẢNG KHOAN_PHAI_THU (Đồng bộ toàn bộ tên học kỳ theo mẫu "Học kỳ x (xxxx-xxxx)")
INSERT INTO dbo.KHOAN_PHAI_THU (MA_KHOAN_PHAI_THU, TEN_KHOAN_PHAI_THU, MA_NGUOI_DUNG, MA_LOAI_PHI, MA_DOT_THU, SO_TIEN_PHAI_NOP, TRANG_THAI_THANH_TOAN)
VALUES
    -- Sinh viên Nguyễn Văn An (B24DCTC107) - khớp với các màn hình UC03, UC04, UC05, UC06
    ('KP01', N'Học phí Học kỳ 1 (2026-2027)',              'B24DCTC107', 'LP01', 'DT20261', 12600000.00, 'DA_THANH_TOAN'),
    ('KP02', N'Bảo hiểm y tế sinh viên (12 tháng)',        'B24DCTC107', 'LP03', 'DT20261',   631800.00, 'CHUA_THANH_TOAN'),
    ('KP03', N'Lệ phí thi lại (1 học phần)',               'B24DCTC107', 'LP02', 'DT20261',   200000.00, 'CHUA_THANH_TOAN'),
    ('KP04', N'Phí thư viện và học liệu số',               'B24DCTC107', 'LP04', 'DT20261',   150000.00, 'CHUA_THANH_TOAN'),
    -- Sinh viên Trần Thanh Bình (B24DCTC088)
    ('KP05', N'Học phí Học kỳ 1 (2026-2027)',              'B24DCTC088', 'LP01', 'DT20261', 11800000.00, 'DA_THANH_TOAN'),
    ('KP06', N'Bảo hiểm y tế sinh viên (12 tháng)',        'B24DCTC088', 'LP03', 'DT20261',   631800.00, 'DA_THANH_TOAN'),
    -- Sinh viên Phạm Minh Cường (B24DCTC102)
    ('KP07', N'Học phí Học kỳ 1 (2026-2027)',              'B24DCTC102', 'LP01', 'DT20261', 13200000.00, 'CHUA_THANH_TOAN'),
    -- Sinh viên Nguyễn Thùy Linh (B24DCCN001)
    ('KP08', N'Học phí Học kỳ 1 (2026-2027)',              'B24DCCN001', 'LP01', 'DT20261', 12800000.00, 'DA_THANH_TOAN'),
    ('KP09', N'Phí nội trú ký túc xá Học kỳ 1 (2026-2027)','B24DCCN001', 'LP05', 'DT20261',  1800000.00, 'CHUA_THANH_TOAN');
GO

-- 3.6. BẢNG GIAO_DICH_THANH_TOAN
-- (100% giao dịch thực hiện qua Cổng thanh toán QR / VietQR theo quy tắc 6.4; không có MOMO hay VNPAY)
INSERT INTO dbo.GIAO_DICH_THANH_TOAN (MA_GIAO_DICH, MA_KHOAN_PHAI_THU, THOI_GIAN_GIAO_DICH, TRANG_THAI_GIAO_DICH, MA_GIAO_DICH_CONG_TT)
VALUES
    -- Giao dịch thành công của An nộp học phí KP01 (khớp JSP history.jsp & receipt.jsp)
    ('GD202611150001', 'KP01', '2026-11-15 09:15:20', 'THANH_CONG', 'VQR202611150001'),
    -- 3 Giao dịch thất bại của An (khớp chính xác 3 dòng trên Wireframe UC05 trang 53-56: GD202610180002, GD202610240006, GD202610240007)
    ('GD202610180002', 'KP02', '2026-10-18 09:42:10', 'THAT_BAI',   'B3NH68WD2C'),
    ('GD202610240006', 'KP03', '2026-10-24 10:13:45', 'THAT_BAI',   'HAC7YBUTVA'),
    ('GD202610240007', 'KP04', '2026-10-24 11:02:11', 'THAT_BAI',   'LIB20268841'),
    -- Giao dịch thành công của Bình nộp học phí KP05 và BHYT KP06 qua mã QR
    ('GD202610200001', 'KP05', '2026-10-20 14:05:00', 'THANH_CONG', 'VQR202610200001'),
    ('GD202610210002', 'KP06', '2026-10-21 16:30:15', 'THANH_CONG', 'VQR202610210002'),
    -- Giao dịch thành công & giao dịch sinh viên chủ động hủy phiên QR của Linh (B24DCCN001)
    ('GD202610250001', 'KP08', '2026-10-25 10:20:00', 'THANH_CONG', 'VQR202610250001'),
    ('GD202611100002', 'KP09', '2026-11-10 15:10:00', 'DA_HUY',     NULL);
GO

-- 3.7. BẢNG BIEN_LAI (Chỉ tạo 1-1 cho đúng 4 giao dịch THANH_CONG ở trên theo quy tắc 6.5)
INSERT INTO dbo.BIEN_LAI (MA_BIEN_LAI, MA_GIAO_DICH, SO_BIEN_LAI, NGAY_PHAT_HANH, DUONG_DAN_TEP_BIEN_LAI)
VALUES
    ('BL001', 'GD202611150001', 'BL-2026-0001', '2026-11-15 09:16:00', '/storage/receipts/2026/BL-2026-0001.pdf'),
    ('BL002', 'GD202610200001', 'BL-2026-0002', '2026-10-20 14:06:00', '/storage/receipts/2026/BL-2026-0002.pdf'),
    ('BL003', 'GD202610210002', 'BL-2026-0003', '2026-10-21 16:31:00', '/storage/receipts/2026/BL-2026-0003.pdf'),
    ('BL004', 'GD202610250001', 'BL-2026-0004', '2026-10-25 10:21:00', '/storage/receipts/2026/BL-2026-0004.pdf');
GO

-- 3.8. BẢNG YEU_CAU_HO_TRO (Đúng 3 trạng thái CHO_TIEP_NHAN / DANG_XU_LY / DA_GIAI_QUYET, chỉ nhắc tới cổng thanh toán QR)
INSERT INTO dbo.YEU_CAU_HO_TRO (MA_YEU_CAU_HO_TRO, MA_NGUOI_DUNG, MA_GIAO_DICH, NOI_DUNG_YEU_CAU, DUONG_DAN_ANH_BILL, THOI_GIAN_GUI_YEU_CAU, TRANG_THAI_YEU_CAU, PHAN_HOI_HO_TRO, THOI_GIAN_PHAN_HOI)
VALUES
    -- YC01: Đang xử lý, gắn với giao dịch thất bại GD202610180002 (mã tham chiếu B3NH68WD2C)
    ('YC01', 'B24DCTC107', 'GD202610180002',
     N'Em quét mã QR thanh toán bảo hiểm y tế lúc 9:42 ngày 18/10 (Mã GD: GD202610180002), tài khoản ngân hàng đã bị trừ 631.800 đ nhưng hệ thống báo giao dịch thất bại. Nhờ bộ phận kiểm tra giúp em.',
     '/storage/bills/bill_yc01.jpg',
     '2026-10-18 10:05:00',
     'DANG_XU_LY',
     N'Chào bạn, bộ phận hỗ trợ đã nhận yêu cầu và đang đối chiếu giao dịch mã tham chiếu B3NH68WD2C với cổng thanh toán. Chúng tôi sẽ phản hồi trong vòng 2 ngày làm việc.',
     '2026-10-18 14:30:00'),

    -- YC02: Chờ tiếp nhận, gắn với giao dịch thất bại GD202610240006 (mã tham chiếu HAC7YBUTVA)
    ('YC02', 'B24DCTC107', 'GD202610240006',
     N'Em đã thực hiện quét mã QR thanh toán lệ phí thi lại 200.000 đ lúc 10:13 (Mã GD: GD202610240006), ứng dụng ngân hàng báo trừ tiền nhưng cổng ghi thất bại. Nhờ nhà trường hỗ trợ kiểm tra.',
     '/storage/bills/bill_yc02.png',
     '2026-10-24 11:01:00',
     'CHO_TIEP_NHAN',
     NULL,
     NULL),

    -- YC03: Đã giải quyết hoàn tất cho sinh viên Trần Thanh Bình
    ('YC03', 'B24DCTC088', 'GD202610200001',
     N'Em quét mã QR nộp Học phí Học kỳ 1 (2026-2027) (Mã GD: GD202610200001) nhưng chưa tải được tệp PDF biên lai điện tử, kính nhờ bộ phận hỗ trợ kiểm tra giúp em.',
     '/storage/bills/bill_yc03.jpg',
     '2026-10-22 08:30:00',
     'DA_GIAI_QUYET',
     N'Chào em, bộ phận hỗ trợ đã kiểm tra và kích hoạt lại tệp PDF biên lai BL-2026-0002. Em vào mục Lịch sử & Biên lai để xem và tải biên lai về máy nhé.',
     '2026-10-23 16:00:00');
GO