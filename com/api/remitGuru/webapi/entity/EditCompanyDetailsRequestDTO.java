package com.api.remitGuru.webapi.entity;

public class EditCompanyDetailsRequestDTO  extends RemitAPIRequestDTO {
	
	private String companyName;
	private String compRegNo;
	private String companyType;
	private String dateOfIncorporation;
	private String natureOfBusiness;
	private String address1;
	private String address2;
	private String city;
	private String state;
	private String postCode;
	private String commAdd1;
	private String commAdd2;
	private String commCity;
	private String commState;
	private String commPostCode;
	private String panNo;
	private String ieCode;
	
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
	public String getCompRegNo() {
		return compRegNo;
	}
	public void setCompRegNo(String compRegNo) {
		this.compRegNo = compRegNo;
	}
	public String getCompanyType() {
		return companyType;
	}
	public void setCompanyType(String companyType) {
		this.companyType = companyType;
	}
	public String getDateOfIncorporation() {
		return dateOfIncorporation;
	}
	public void setDateOfIncorporation(String dateOfIncorporation) {
		this.dateOfIncorporation = dateOfIncorporation;
	}
	public String getNatureOfBusiness() {
		return natureOfBusiness;
	}
	public void setNatureOfBusiness(String natureOfBusiness) {
		this.natureOfBusiness = natureOfBusiness;
	}
	public String getAddress1() {
		return address1;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
	}
	public String getAddress2() {
		return address2;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getPostCode() {
		return postCode;
	}
	public void setPostCode(String postCode) {
		this.postCode = postCode;
	}
	public String getCommAdd1() {
		return commAdd1;
	}
	public void setCommAdd1(String commAdd1) {
		this.commAdd1 = commAdd1;
	}
	public String getCommAdd2() {
		return commAdd2;
	}
	public void setCommAdd2(String commAdd2) {
		this.commAdd2 = commAdd2;
	}
	public String getCommCity() {
		return commCity;
	}
	public void setCommCity(String commCity) {
		this.commCity = commCity;
	}
	public String getCommState() {
		return commState;
	}
	public void setCommState(String commState) {
		this.commState = commState;
	}
	public String getCommPostCode() {
		return commPostCode;
	}
	public void setCommPostCode(String commPostCode) {
		this.commPostCode = commPostCode;
	}
	public String getPanNo() {
		return panNo;
	}
	public void setPanNo(String panNo) {
		this.panNo = panNo;
	}
	public String getIeCode() {
		return ieCode;
	}
	public void setIeCode(String ieCode) {
		this.ieCode = ieCode;
	}
	@Override
	public String toString() {
		return "EditCompanyDetailsRequestDTO [companyName=" + companyName + ", compRegNo=" + compRegNo
				+ ", companyType=" + companyType + ", dateOfIncorporation=" + dateOfIncorporation
				+ ", natureOfBusiness=" + natureOfBusiness + ", address1=" + address1 + ", address2=" + address2
				+ ", city=" + city + ", state=" + state + ", postCode=" + postCode + ", commAdd1=" + commAdd1
				+ ", commAdd2=" + commAdd2 + ", commCity=" + commCity + ", commState=" + commState + ", commPostCode="
				+ commPostCode + ", panNo=" + panNo + ", ieCode=" + ieCode + "]";
	}		
}
