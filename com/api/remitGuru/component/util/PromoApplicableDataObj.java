package com.api.remitGuru.component.util;

public class PromoApplicableDataObj implements java.io.Serializable {
	

	private static final long serialVersionUID = -3612139778157589453L;
	
	private String promoCode = null;
	private boolean isPromoApplicable = false;
	private String promoFlatPercFlag = null;
	private String promoValue = null;
	private String promoText = null;
	private String promoType = null;
	private boolean isCappingApplicable = false;
	private String cappingCurrency = null;
	private String maxCapping = null; 
	public String getPromoCode() {
		return promoCode;
	}
	public void setPromoCode(String promoCode) {
		this.promoCode = promoCode;
	}
	public boolean isPromoApplicable() {
		return isPromoApplicable;
	}
	public void setPromoApplicable(boolean isPromoApplicable) {
		this.isPromoApplicable = isPromoApplicable;
	}
	public String getPromoFlatPercFlag() {
		return promoFlatPercFlag;
	}
	public void setPromoFlatPercFlag(String promoFlatPercFlag) {
		this.promoFlatPercFlag = promoFlatPercFlag;
	}
	public String getPromoValue() {
		return promoValue;
	}
	public void setPromoValue(String promoValue) {
		this.promoValue = promoValue;
	}
	public String getPromoText() {
		return promoText;
	}
	public void setPromoText(String promoText) {
		this.promoText = promoText;
	}
	public String getPromoType() {
		return promoType;
	}
	public void setPromoType(String promoType) {
		this.promoType = promoType;
	}
	
	public String getCappingCurrency() {
		return cappingCurrency;
	}
	public void setCappingCurrency(String cappingCurrency) {
		this.cappingCurrency = cappingCurrency;
	}
	public String getMaxCapping() {
		return maxCapping;
	}
	public void setMaxCapping(String maxCapping) {
		this.maxCapping = maxCapping;
	}
	
	public boolean isCappingApplicable() {
		return isCappingApplicable;
	}
	public void setCappingApplicable(boolean isCappingApplicable) {
		this.isCappingApplicable = isCappingApplicable;
	}
	
	@Override
	public String toString() {
		return "PromoApplicableDataObj [promoCode=" + promoCode + ", isPromoApplicable=" + isPromoApplicable
				+ ", promoFlatPercFlag=" + promoFlatPercFlag + ", promoValue=" + promoValue + ", promoText=" + promoText
				+ ", promoType=" + promoType + ", isCappingApplicable=" + isCappingApplicable + ", cappingCurrency="
				+ cappingCurrency + ", maxCapping=" + maxCapping + "]";
	}
	
}