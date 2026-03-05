package com.api.remitGuru.webapi.entity;

public class SubDollarTransferRequestDTO extends RemitAPIRequestDTO {

	private String achAccId;
	private String creditValue1;
	private String creditValue2;
	private String creditValue3;
	
	public String getCreditValue3() {
		return creditValue3;
	}
	public void setCreditValue3(String creditValue3) {
		this.creditValue3 = creditValue3;
	}
	public String getAchAccId() {
		return achAccId;
	}
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	public String getCreditValue1() {
		return creditValue1;
	}
	public void setCreditValue1(String creditValue1) {
		this.creditValue1 = creditValue1;
	}
	public String getCreditValue2() {
		return creditValue2;
	}
	public void setCreditValue2(String creditValue2) {
		this.creditValue2 = creditValue2;
	}
	@Override
	public String toString() {
		return "SubDollarTransferRequestDTO [achAccId=" + achAccId + ", creditValue1=" + creditValue1
				+ ", creditValue2=" + creditValue2 + ", creditValue3=" + creditValue3 + "]";
	}
}
