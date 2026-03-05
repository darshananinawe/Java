package com.api.remitGuru.webapi.entity;

public class QrCodeDetailsRequestDTO extends RemitAPIRequestDTO  {

	private String  dateOfScan;
	private String branchCode;
	private String typeOfInterAction;
	private String deviceIdentifier;
	
	public String getDateOfScan() {
		return dateOfScan;
	}
	public void setDateOfScan(String dateOfScan) {
		this.dateOfScan = dateOfScan;
	}
	public String getBranchCode() {
		return branchCode;
	}
	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}
	public String getTypeOfInterAction() {
		return typeOfInterAction;
	}
	public void setTypeOfInterAction(String typeOfInterAction) {
		this.typeOfInterAction = typeOfInterAction;
	}
	public String getDeviceIdentifier() {
		return deviceIdentifier;
	}
	public void setDeviceIdentifier(String deviceIdentifier) {
		this.deviceIdentifier = deviceIdentifier;
	}
	
	@Override
	public String toString() {
		return "QrCodeDetailsRequestDTO [dateOfScan=" + dateOfScan + ", branchCode=" + branchCode
				+ ", typeOfInterAction=" + typeOfInterAction + ", deviceIdentifier=" + deviceIdentifier + "]";
	}
	
}
