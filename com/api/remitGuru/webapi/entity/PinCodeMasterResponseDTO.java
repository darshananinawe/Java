package com.api.remitGuru.webapi.entity;

public class PinCodeMasterResponseDTO extends RemitAPIResponseDTO{
	
	private String countryCode;
	private String pincodeState;
	private String pincodeDistrict;
	private String coreStateCode;
	private String coreStateName;
	private String pincodeCity;
	private String coreCityCode;
	private String coreCityName;
	private String pinCode;
	private String effectiveDate;
	private String ineffectiveDate;
	private String internalFlag;
	private String lat;
	private String lng;
	private String isActive;
	
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	
	public String getPincodeState() {
		return pincodeState;
	}
	public void setPincodeState(String pincodeState) {
		this.pincodeState = pincodeState;
	}
	
	public String getPincodeDistrict() {
		return pincodeDistrict;
	}
	public void setPincodeDistrict(String pincodeDistrict) {
		this.pincodeDistrict = pincodeDistrict;
	}
	
	public String getCoreStateCode() {
		return coreStateCode;
	}
	public void setCoreStateCode(String coreStateCode) {
		this.coreStateCode = coreStateCode;
	}
	
	public String getCoreStateName() {
		return coreStateName;
	}
	public void setCoreStateName(String coreStateName) {
		this.coreStateName = coreStateName;
	}
	
	public String getPincodeCity() {
		return pincodeCity;
	}
	public void setPincodeCity(String pincodeCity) {
		this.pincodeCity = pincodeCity;
	}
	
	public String getCoreCityCode() {
		return coreCityCode;
	}
	public void setCoreCityCode(String coreCityCode) {
		this.coreCityCode = coreCityCode;
	}
	
	public String getCoreCityName() {
		return coreCityName;
	}
	public void setCoreCityName(String coreCityName) {
		this.coreCityName = coreCityName;
	}
	
	public String getPinCode() {
		return pinCode;
	}
	public void setPinCode(String pinCode) {
		this.pinCode = pinCode;
	}
	
	public String getEffectiveDate() {
		return effectiveDate;
	}
	public void setEffectiveDate(String effectiveDate) {
		this.effectiveDate = effectiveDate;
	}
	
	public String getIneffectiveDate() {
		return ineffectiveDate;
	}
	public void setIneffectiveDate(String ineffectiveDate) {
		this.ineffectiveDate = ineffectiveDate;
	}
	
	public String getInternalFlag() {
		return internalFlag;
	}
	public void setInternalFlag(String internalFlag) {
		this.internalFlag = internalFlag;
	}
	
	public String getLat() {
		return lat;
	}
	public void setLat(String lat) {
		this.lat = lat;
	}
	
	public String getLng() {
		return lng;
	}
	public void setLng(String lng) {
		this.lng = lng;
	}
	
	public String getIsActive() {
		return isActive;
	}
	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}
	
	@Override
	public String toString() {
		return "ReferralDetailsResDTO [countryCode=" + countryCode + ","
				+ " pincodeState=" + pincodeState + ", pincodeDistrict="
				+ pincodeDistrict + ", coreStateCode=" + coreStateCode + ", coreStateName=" + coreStateName
				+ ", pincodeCity=" + pincodeCity + ", coreCityCode=" + coreCityCode + ", coreCityCode=" +coreCityCode+ ", coreCityName=" +coreCityName+ ", pinCode=" +pinCode+ ", effectiveDate=" +effectiveDate+", ineffectiveDate=" +ineffectiveDate+ ", internalFlag="+internalFlag+ ", lat="+lat+", lng="+lng+", isActive="+isActive+ "]";
	}
	
}
