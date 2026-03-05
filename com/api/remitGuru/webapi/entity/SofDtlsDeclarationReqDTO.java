package com.api.remitGuru.webapi.entity;

public class SofDtlsDeclarationReqDTO extends RemitAPIRequestDTO {

	private String sofDtlsId;
	private String firstName;
	private String lastName;
	private String relationId;
	private String dob;
	private String professionId;
	private String nationality;
	private String countryOfEmployer;
	private String raceId;
	private String companyName;
	private String designation;
	private String incmId;
	private String networth;
	
	public String getSofDtlsId() {
		return sofDtlsId;
	}
	public void setSofDtlsId(String sofDtlsId) {
		this.sofDtlsId = sofDtlsId;
	}
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getRelationId() {
		return relationId;
	}
	public void setRelationId(String relationId) {
		this.relationId = relationId;
	}
	public String getDob() {
		return dob;
	}
	public void setDob(String dob) {
		this.dob = dob;
	}
	public String getProfessionId() {
		return professionId;
	}
	public void setProfessionId(String professionId) {
		this.professionId = professionId;
	}
	public String getNationality() {
		return nationality;
	}
	public void setNationality(String nationality) {
		this.nationality = nationality;
	}
	public String getCountryOfEmployer() {
		return countryOfEmployer;
	}
	public void setCountryOfEmployer(String countryOfEmployer) {
		this.countryOfEmployer = countryOfEmployer;
	}
	public String getRaceId() {
		return raceId;
	}
	public void setRaceId(String raceId) {
		this.raceId = raceId;
	}
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
	public String getDesignation() {
		return designation;
	}
	public void setDesignation(String designation) {
		this.designation = designation;
	}
	public String getIncmId() {
		return incmId;
	}
	public void setIncmId(String incmId) {
		this.incmId = incmId;
	}
	public String getNetworth() {
		return networth;
	}
	public void setNetworth(String networth) {
		this.networth = networth;
	}
	
	@Override
	public String toString() {
		return "SofDtlsDeclarationReqDTO [sofDtlsId=" + sofDtlsId + ", firstName=" + firstName + ", lastName="
				+ lastName + ", relationId=" + relationId + ", dob=" + dob + ", professionId=" + professionId
				+ ", nationality=" + nationality + ", countryOfEmployer=" + countryOfEmployer + ", raceId=" + raceId
				+ ", companyName=" + companyName + ", designation=" + designation + ", incmId=" + incmId + ", networth="
				+ networth + "]";
	}
}
