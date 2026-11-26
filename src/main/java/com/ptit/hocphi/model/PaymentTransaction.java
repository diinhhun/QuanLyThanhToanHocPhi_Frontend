package com.ptit.hocphi.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class PaymentTransaction {
    private String maGiaoDich;
    private String maKhoanPhaiThu;
    private Timestamp thoiGianGiaoDich;
    private String trangThaiGiaoDich; // CHO_THANH_TOAN, DA_HUY, THAT_BAI, THANH_CONG
    private String maGiaoDichCongTT;

    // Join fields
    private String tenKhoanThu;
    private BigDecimal soTien;
    private String tenDotThu;
    private String maSinhVien;
    private String hoTenSinhVien;
    private String soBienLai;
    private String phuongThuc = "VietQR";

    public PaymentTransaction() {}

    public String getMaGiaoDich() {
        return maGiaoDich;
    }

    public void setMaGiaoDich(String maGiaoDich) {
        this.maGiaoDich = maGiaoDich;
    }

    public String getMaKhoanPhaiThu() {
        return maKhoanPhaiThu;
    }

    public void setMaKhoanPhaiThu(String maKhoanPhaiThu) {
        this.maKhoanPhaiThu = maKhoanPhaiThu;
    }

    public Timestamp getThoiGianGiaoDich() {
        return thoiGianGiaoDich;
    }

    public void setThoiGianGiaoDich(Timestamp thoiGianGiaoDich) {
        this.thoiGianGiaoDich = thoiGianGiaoDich;
    }

    public String getTrangThaiGiaoDich() {
        return trangThaiGiaoDich;
    }

    public void setTrangThaiGiaoDich(String trangThaiGiaoDich) {
        this.trangThaiGiaoDich = trangThaiGiaoDich;
    }

    public String getMaGiaoDichCongTT() {
        return maGiaoDichCongTT;
    }

    public void setMaGiaoDichCongTT(String maGiaoDichCongTT) {
        this.maGiaoDichCongTT = maGiaoDichCongTT;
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

    public String getSoBienLai() {
        return soBienLai;
    }

    public void setSoBienLai(String soBienLai) {
        this.soBienLai = soBienLai;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }
}

