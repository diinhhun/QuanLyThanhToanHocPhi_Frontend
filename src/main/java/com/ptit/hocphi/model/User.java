package com.ptit.hocphi.model;

public class User {
    private String maNguoiDung;
    private String tenDangNhap;
    private String matKhauHash;
    private String vaiTro; // Admin, SinhVien, BoPhanHoTro
    private String trangThaiTaiKhoan; // HOAT_DONG, BI_KHOA
    private String hoTen;
    private String email;
    private String soDienThoai;

    public User() {}

    public User(String maNguoiDung, String tenDangNhap, String matKhauHash, String vaiTro,
                String trangThaiTaiKhoan, String hoTen, String email, String soDienThoai) {
        this.maNguoiDung = maNguoiDung;
        this.tenDangNhap = tenDangNhap;
        this.matKhauHash = matKhauHash;
        this.vaiTro = vaiTro;
        this.trangThaiTaiKhoan = trangThaiTaiKhoan;
        this.hoTen = hoTen;
        this.email = email;
        this.soDienThoai = soDienThoai;
    }

    public String getMaNguoiDung() {
        return maNguoiDung;
    }

    public void setMaNguoiDung(String maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getMatKhauHash() {
        return matKhauHash;
    }

    public void setMatKhauHash(String matKhauHash) {
        this.matKhauHash = matKhauHash;
    }

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }

    public String getTrangThaiTaiKhoan() {
        return trangThaiTaiKhoan;
    }

    public void setTrangThaiTaiKhoan(String trangThaiTaiKhoan) {
        this.trangThaiTaiKhoan = trangThaiTaiKhoan;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getRoleKey() {
        if (vaiTro == null) return "student";
        String v = vaiTro.trim();
        if ("ADMIN".equalsIgnoreCase(v) || "Admin".equalsIgnoreCase(v)) return "admin";
        if ("BO_PHAN_HO_TRO".equalsIgnoreCase(v) || "BoPhanHoTro".equalsIgnoreCase(v)) return "staff";
        if ("SINH_VIEN".equalsIgnoreCase(v) || "SinhVien".equalsIgnoreCase(v)) return "student";
        return vaiTro.toLowerCase();
    }
}

