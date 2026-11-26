package com.ptit.hocphi.model;

import java.math.BigDecimal;
import java.sql.Date;

public class FeePayment {
    private String maKhoanPhaiThu;
    private String tenKhoanPhaiThu;
    private String maNguoiDung;
    private String maLoaiPhi;
    private String maDotThu;
    private BigDecimal soTienPhaiNop;
    private String trangThaiThanhToan; // CHUA_THANH_TOAN, DA_THANH_TOAN

    // Join fields
    private String tenLoaiPhi;
    private String tenDotThu;
    private Date hanThanhToan;
    private String hoTenSinhVien;
    private String maLop;
    private String nganhHoc;

    public FeePayment() {}

    public String getMaKhoanPhaiThu() {
        return maKhoanPhaiThu;
    }

    public void setMaKhoanPhaiThu(String maKhoanPhaiThu) {
        this.maKhoanPhaiThu = maKhoanPhaiThu;
    }

    public String getTenKhoanPhaiThu() {
        return tenKhoanPhaiThu;
    }

    public void setTenKhoanPhaiThu(String tenKhoanPhaiThu) {
        this.tenKhoanPhaiThu = tenKhoanPhaiThu;
    }

    public String getMaNguoiDung() {
        return maNguoiDung;
    }

    public void setMaNguoiDung(String maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String getMaLoaiPhi() {
        return maLoaiPhi;
    }

    public void setMaLoaiPhi(String maLoaiPhi) {
        this.maLoaiPhi = maLoaiPhi;
    }

    public String getMaDotThu() {
        return maDotThu;
    }

    public void setMaDotThu(String maDotThu) {
        this.maDotThu = maDotThu;
    }

    public BigDecimal getSoTienPhaiNop() {
        return soTienPhaiNop;
    }

    public void setSoTienPhaiNop(BigDecimal soTienPhaiNop) {
        this.soTienPhaiNop = soTienPhaiNop;
    }

    public String getTrangThaiThanhToan() {
        return trangThaiThanhToan;
    }

    public void setTrangThaiThanhToan(String trangThaiThanhToan) {
        this.trangThaiThanhToan = trangThaiThanhToan;
    }

    public String getTenLoaiPhi() {
        return tenLoaiPhi;
    }

    public void setTenLoaiPhi(String tenLoaiPhi) {
        this.tenLoaiPhi = tenLoaiPhi;
    }

    public String getTenDotThu() {
        return tenDotThu;
    }

    public void setTenDotThu(String tenDotThu) {
        this.tenDotThu = tenDotThu;
    }

    public Date getHanThanhToan() {
        return hanThanhToan;
    }

    public void setHanThanhToan(Date hanThanhToan) {
        this.hanThanhToan = hanThanhToan;
    }

    public String getHoTenSinhVien() {
        return hoTenSinhVien;
    }

    public void setHoTenSinhVien(String hoTenSinhVien) {
        this.hoTenSinhVien = hoTenSinhVien;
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

