package com.api.oneRemit.msad.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ADUserInfo {

	String displayName;
	String givenName;
	String jobTitle;
	String mail;
	String mobilePhone;
	String officeLocation;
	String surname;
	String userPrincipalName;
	String id;
	
	public ADUserInfo() {
	}

	public String getDisplayName() {
		return displayName;
	}

	public String getGivenName() {
		return givenName;
	}

	public String getJobTitle() {
		return jobTitle;
	}

	public String getMail() {
		return mail;
	}

	public String getMobilePhone() {
		return mobilePhone;
	}

	public String getOfficeLocation() {
		return officeLocation;
	}

	public String getSurname() {
		return surname;
	}

	public String getUserPrincipalName() {
		return userPrincipalName;
	}

	public String getId() {
		return id;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public void setGivenName(String givenName) {
		this.givenName = givenName;
	}

	public void setJobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
	}

	public void setMail(String mail) {
		this.mail = mail;
	}

	public void setMobilePhone(String mobilePhone) {
		this.mobilePhone = mobilePhone;
	}

	public void setOfficeLocation(String officeLocation) {
		this.officeLocation = officeLocation;
	}

	public void setSurname(String surname) {
		this.surname = surname;
	}

	public void setUserPrincipalName(String userPrincipalName) {
		this.userPrincipalName = userPrincipalName;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String toString() {
		return "ADUserInfo [displayName=" + displayName + ", givenName=" + givenName + ", jobTitle=" + jobTitle
				+ ", mail=" + mail + ", mobilePhone=" + mobilePhone + ", officeLocation=" + officeLocation
				+ ", surname=" + surname + ", userPrincipalName=" + userPrincipalName + ", id=" + id + "]";
	}
	
	
}
