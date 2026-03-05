package com.api.remitGuru.webapi.entity;

public class KiaRequestDTO extends RemitAPIRequestDTO {

	// for scanIndividual
	private String authToken;
	private String name;
	private String dateOfBirth;
	private String country;
	private String nationalId;
	private String listName;
	private String sourceSystem;
	private String nameMatchPercent;
	private String overallMatchPercent;
	private String topRecordCount;
	private String additionalDetails;

	public String getAdditionalDetails() {
		return additionalDetails;
	}

	public void setAdditionalDetails(String additionalDetails) {
		this.additionalDetails = additionalDetails;
	}

	public String getAuthToken() {
		return authToken;
	}

	public void setAuthToken(String authToken) {
		this.authToken = authToken;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getNationalId() {
		return nationalId;
	}

	public void setNationalId(String nationalId) {
		this.nationalId = nationalId;
	}

	public String getListName() {
		return listName;
	}

	public void setListName(String listName) {
		this.listName = listName;
	}

	public String getSourceSystem() {
		return sourceSystem;
	}

	public void setSourceSystem(String sourceSystem) {
		this.sourceSystem = sourceSystem;
	}

	public String getNameMatchPercent() {
		return nameMatchPercent;
	}

	public void setNameMatchPercent(String nameMatchPercent) {
		this.nameMatchPercent = nameMatchPercent;
	}

	public String getOverallMatchPercent() {
		return overallMatchPercent;
	}

	public void setOverallMatchPercent(String overallMatchPercent) {
		this.overallMatchPercent = overallMatchPercent;
	}

	public String getTopRecordCount() {
		return topRecordCount;
	}

	public void setTopRecordCount(String topRecordCount) {
		this.topRecordCount = topRecordCount;
	}

	@Override
	public String toString() {
		return "KiaRequestDTO [authToken=" + authToken + ", name=" + name + ", dateOfBirth=" + dateOfBirth + ", country=" + country + ", nationalId=" + nationalId + ", listName=" + listName + ", sourceSystem=" + sourceSystem + ", nameMatchPercent=" + nameMatchPercent + ", overallMatchPercent=" + overallMatchPercent + ", topRecordCount="
				+ topRecordCount + "]";
	}

}
