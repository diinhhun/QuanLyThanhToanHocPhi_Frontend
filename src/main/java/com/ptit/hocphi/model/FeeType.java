package com.ptit.hocphi.model;

public class FeeType {
    private String maLoaiPhi;
    private String tenLoaiPhi;
    private String moTa;

    public FeeType() {}

    public FeeType(String maLoaiPhi, String tenLoaiPhi, String moTa) {
        this.maLoaiPhi = maLoaiPhi;
        this.tenLoaiPhi = tenLoaiPhi;
        this.moTa = moTa;
    }

    public String getMaLoaiPhi() {
        return maLoaiPhi;
    }

    public void setMaLoaiPhi(String maLoaiPhi) {
        this.maLoaiPhi = maLoaiPhi;
    }

    public String getTenLoaiPhi() {
        return tenLoaiPhi;
    }

    public void setTenLoaiPhi(String tenLoaiPhi) {
        this.tenLoaiPhi = tenLoaiPhi;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}

