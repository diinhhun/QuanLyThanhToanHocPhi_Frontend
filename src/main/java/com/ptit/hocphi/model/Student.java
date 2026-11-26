package com.ptit.hocphi.model;

public class Student extends User {
    private String maLop;
    private String nganhHoc;

    public Student() {
        super();
    }

    public Student(String maNguoiDung, String tenDangNhap, String matKhauHash, String vaiTro,
                   String trangThaiTaiKhoan, String hoTen, String email, String soDienThoai,
                   String maLop, String nganhHoc) {
        super(maNguoiDung, tenDangNhap, matKhauHash, vaiTro, trangThaiTaiKhoan, hoTen, email, soDienThoai);
        this.maLop = maLop;
        this.nganhHoc = nganhHoc;
    }

    public String getMaLop() {
        return maLop;
    }

    public void setMaLop(String maLop) {
        this.maLop = maLop;
    }

    public String getNganhHoc() {
        return nganhHoc;
    }

    public void setNganhHoc(String nganhHoc) {
        this.nganhHoc = nganhHoc;
    }
}

