package com.api.remitGuru.webapi.entity;

public class WiseRegistrationResponseDTO extends RemitAPIResponseDTO {
	
	private String accessToken;
	private String refreshToken;
	private String email;
	private String firstName;
	private String lastName;
	private String phoneNumber;
	private String occupation;
	private String addressData;
	private String wiseExistingUser;
	
	public String getAccessToken() {
		return accessToken;
	}
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	public String getRefreshToken() {
		return refreshToken;
	}
	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}
	
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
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
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getOccupation() {
		return occupation;
	}
	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}
	public String getAddressData() {
		return addressData;
	}
	public void setAddressData(String addressData) {
		this.addressData = addressData;
	}
	public String getWiseExistingUser() {
		return wiseExistingUser;
	}
	public void setWiseExistingUser(String wiseExistingUser) {
		this.wiseExistingUser = wiseExistingUser;
	}
	@Override
	public String toString() {
		return "WiseRegistrationResponseDTO [accessToken=" + accessToken + ", refreshToken=" + refreshToken + ", email="
				+ email + ", firstName=" + firstName + ", lastName=" + lastName + ", phoneNumber=" + phoneNumber
				+ ", occupation=" + occupation + ", addressData=" + addressData + ", wiseExistingUser=" + wiseExistingUser + "]";
	}
	
}
