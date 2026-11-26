package com.ptit.hocphi.model;

import java.sql.Date;

public class FeePeriod {
    private String maDotThu;
    private String tenDotThu;
    private Date ngayBatDau;
    private Date hanThanhToan;

    public FeePeriod() {}

    public FeePeriod(String maDotThu, String tenDotThu, Date ngayBatDau, Date hanThanhToan) {
        this.maDotThu = maDotThu;
        this.tenDotThu = tenDotThu;
        this.ngayBatDau = ngayBatDau;
        this.hanThanhToan = hanThanhToan;
    }

    public String getMaDotThu() {
        return maDotThu;
    }

    public void setMaDotThu(String maDotThu) {
        this.maDotThu = maDotThu;
    }

    public String getTenDotThu() {
        return tenDotThu;
    }

    public void setTenDotThu(String tenDotThu) {
        this.tenDotThu = tenDotThu;
    }

    public Date getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(Date ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }

    public Date getHanThanhToan() {
        return hanThanhToan;
    }

    public void setHanThanhToan(Date hanThanhToan) {
        this.hanThanhToan = hanThanhToan;
    }
}

