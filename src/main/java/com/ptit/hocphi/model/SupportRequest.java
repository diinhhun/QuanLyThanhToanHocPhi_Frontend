package com.ptit.hocphi.model;

import java.sql.Timestamp;

public class SupportRequest {
    private String maYeuCauHoTro;
    private String maNguoiDung;
    private String noiDungYeuCau;
    private String duongDanAnhBill;
    private Timestamp thoiGianGuiYeuCau;
    private String trangThaiYeuCau; // CHO_TIEP_NHAN, DANG_XU_LY, DA_GIAI_QUYET
    private String phanHoiHoTro;
    private Timestamp thoiGianPhanHoi;

    // Join fields
    private String hoTenSinhVien;
    private String maLop;
    private String email;
    private String soDienThoai;
    private String tieuDe;
    private String maGiaoDichLienQuan;
    private String maNguoiXuLy;
    private String tenNguoiXuLy;

    public SupportRequest() {}

    public String getMaNguoiXuLy() {
        return maNguoiXuLy;
    }

    public void setMaNguoiXuLy(String maNguoiXuLy) {
        this.maNguoiXuLy = maNguoiXuLy;
    }

    public String getTenNguoiXuLy() {
        return tenNguoiXuLy;
    }

    public void setTenNguoiXuLy(String tenNguoiXuLy) {
        this.tenNguoiXuLy = tenNguoiXuLy;
    }

    public String getMaYeuCauHoTro() {
        return maYeuCauHoTro;
    }

    public void setMaYeuCauHoTro(String maYeuCauHoTro) {
        this.maYeuCauHoTro = maYeuCauHoTro;
    }

    public String getMaNguoiDung() {
        return maNguoiDung;
    }

    public void setMaNguoiDung(String maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String getNoiDungYeuCau() {
        return noiDungYeuCau;
    }

    public void setNoiDungYeuCau(String noiDungYeuCau) {
        this.noiDungYeuCau = noiDungYeuCau;
    }

    public String getDuongDanAnhBill() {
        return duongDanAnhBill;
    }

    public void setDuongDanAnhBill(String duongDanAnhBill) {
        this.duongDanAnhBill = duongDanAnhBill;
    }

    public Timestamp getThoiGianGuiYeuCau() {
        return thoiGianGuiYeuCau;
    }

    public void setThoiGianGuiYeuCau(Timestamp thoiGianGuiYeuCau) {
        this.thoiGianGuiYeuCau = thoiGianGuiYeuCau;
    }

    public String getTrangThaiYeuCau() {
        return trangThaiYeuCau;
    }

    public void setTrangThaiYeuCau(String trangThaiYeuCau) {
        this.trangThaiYeuCau = trangThaiYeuCau;
    }

    public String getPhanHoiHoTro() {
        return phanHoiHoTro;
    }

    public void setPhanHoiHoTro(String phanHoiHoTro) {
        this.phanHoiHoTro = phanHoiHoTro;
    }

    public Timestamp getThoiGianPhanHoi() {
        return thoiGianPhanHoi;
    }

    public void setThoiGianPhanHoi(Timestamp thoiGianPhanHoi) {
        this.thoiGianPhanHoi = thoiGianPhanHoi;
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

    public String getTieuDe() {
        return tieuDe;
    }

    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }

    public String getMaGiaoDichLienQuan() {
        return maGiaoDichLienQuan;
    }

    public void setMaGiaoDichLienQuan(String maGiaoDichLienQuan) {
        this.maGiaoDichLienQuan = maGiaoDichLienQuan;
    }
}

