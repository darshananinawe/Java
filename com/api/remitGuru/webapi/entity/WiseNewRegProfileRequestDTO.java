package com.api.remitGuru.webapi.entity;

public class WiseNewRegProfileRequestDTO extends RemitAPIRequestDTO {
	
	private String loginId ; 
	private String country;
	private String firstLine;
	private String postCode;
	private String city;
	private String state;
	private String occupation;
	
	// for identification document
	private String uniqueIdentifierType;
	private String uniqueIdentifierValue;
	private String issueDate;
	private String issuerCountry;
	private String issuerState;
	private String expiryDate;
	
	private String userData;
	
	public String getUserData() {
		return userData;
	}
	public void setUserData(String userData) {
		this.userData = userData;
	}
	public String getUniqueIdentifierType() {
		return uniqueIdentifierType;
	}
	public void setUniqueIdentifierType(String uniqueIdentifierType) {
		this.uniqueIdentifierType = uniqueIdentifierType;
	}
	public String getUniqueIdentifierValue() {
		return uniqueIdentifierValue;
	}
	public void setUniqueIdentifierValue(String uniqueIdentifierValue) {
		this.uniqueIdentifierValue = uniqueIdentifierValue;
	}
	public String getIssueDate() {
		return issueDate;
	}
	public void setIssueDate(String issueDate) {
		this.issueDate = issueDate;
	}
	public String getIssuerCountry() {
		return issuerCountry;
	}
	public void setIssuerCountry(String issuerCountry) {
		this.issuerCountry = issuerCountry;
	}
	public String getIssuerState() {
		return issuerState;
	}
	public void setIssuerState(String issuerState) {
		this.issuerState = issuerState;
	}
	public String getExpiryDate() {
		return expiryDate;
	}
	public void setExpiryDate(String expiryDate) {
		this.expiryDate = expiryDate;
	}
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getFirstLine() {
		return firstLine;
	}
	public void setFirstLine(String firstLine) {
		this.firstLine = firstLine;
	}
	public String getPostCode() {
		return postCode;
	}
	public void setPostCode(String postCode) {
		this.postCode = postCode;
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
	public String getOccupation() {
		return occupation;
	}
	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}
	
	@Override
	public String toString() {
		return "WiseNewRegProfileRequestDTO [loginId=" + loginId + ", country=" + country + ", firstLine=" + firstLine + ", postCode=" + postCode + ", city=" + city + ", state=" + state + ", occupation=" + occupation + ", uniqueIdentifierType=" + uniqueIdentifierType + ", uniqueIdentifierValue=" + uniqueIdentifierValue + ", issueDate=" + issueDate
				+ ", issuerCountry=" + issuerCountry + ", issuerState=" + issuerState + ", expiryDate=" + expiryDate + ", userData=" + userData + "]";
	}
	
	

}
