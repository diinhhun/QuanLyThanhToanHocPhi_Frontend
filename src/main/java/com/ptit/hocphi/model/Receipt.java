package com.ptit.hocphi.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Receipt {
    private String maBienLai;
    private String maGiaoDich;
    private String soBienLai;
    private Timestamp ngayPhatHanh;
    private String duongDanTepBienLai;

    // Join fields
    private String maKhoanThu;
    private String tenKhoanThu;
    private BigDecimal soTien;
    private String tenDotThu;
    private String maSinhVien;
    private String hoTenSinhVien;
    private String maLop;
    private String nganhHoc;
    private String email;
    private String soDienThoai;
    private Timestamp thoiGianGiaoDich;
    private String phuongThuc = "VietQR";
    private String lookupCode;

    public Receipt() {}

    public String getMaBienLai() {
        return maBienLai;
    }

    public void setMaBienLai(String maBienLai) {
        this.maBienLai = maBienLai;
    }

    public String getMaGiaoDich() {
        return maGiaoDich;
    }

    public void setMaGiaoDich(String maGiaoDich) {
        this.maGiaoDich = maGiaoDich;
    }

    public String getSoBienLai() {
        return soBienLai;
    }

    public void setSoBienLai(String soBienLai) {
        this.soBienLai = soBienLai;
    }

    public Timestamp getNgayPhatHanh() {
        return ngayPhatHanh;
    }

    public void setNgayPhatHanh(Timestamp ngayPhatHanh) {
        this.ngayPhatHanh = ngayPhatHanh;
    }

    public String getDuongDanTepBienLai() {
        return duongDanTepBienLai;
    }

    public void setDuongDanTepBienLai(String duongDanTepBienLai) {
        this.duongDanTepBienLai = duongDanTepBienLai;
    }

    public String getMaKhoanThu() {
        return maKhoanThu;
    }

    public void setMaKhoanThu(String maKhoanThu) {
        this.maKhoanThu = maKhoanThu;
    }

    public String getTenKhoanThu() {
        return tenKhoanThu;
    }

    public void setTenKhoanThu(String tenKhoanThu) {
        this.tenKhoanThu = tenKhoanThu;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public String getTenDotThu() {
        return tenDotThu;
    }

    public void setTenDotThu(String tenDotThu) {
        this.tenDotThu = tenDotThu;
    }

    public String getMaSinhVien() {
        return maSinhVien;
    }

    public void setMaSinhVien(String maSinhVien) {
        this.maSinhVien = maSinhVien;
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

    public Timestamp getThoiGianGiaoDich() {
        return thoiGianGiaoDich;
    }

    public void setThoiGianGiaoDich(Timestamp thoiGianGiaoDich) {
        this.thoiGianGiaoDich = thoiGianGiaoDich;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public String getLookupCode() {
        return lookupCode;
    }

    public void setLookupCode(String lookupCode) {
        this.lookupCode = lookupCode;
    }
}

