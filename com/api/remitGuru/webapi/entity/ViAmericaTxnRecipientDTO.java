package com.api.remitGuru.webapi.entity;

public class ViAmericaTxnRecipientDTO extends RemitAPIRequestDTO {

	private String address;
	private String address2;
	private String location;
	private String cityId;
	private String firstName;
	private String middleName;
	private String recipientuuid;
	private String lastName;
	private String phone1;
	private String secondLastName;
	private String secondName;
	private String stateId;

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getAddress2() {
		return address2;
	}

	public void setAddress2(String address2) {
		this.address2 = address2;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getCityId() {
		return cityId;
	}

	public void setCityId(String cityId) {
		this.cityId = cityId;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getMiddleName() {
		return middleName;
	}

	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}

	public String getRecipientuuid() {
		return recipientuuid;
	}

	public void setRecipientuuid(String recipientuuid) {
		this.recipientuuid = recipientuuid;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getPhone1() {
		return phone1;
	}

	public void setPhone1(String phone1) {
		this.phone1 = phone1;
	}

	public String getSecondLastName() {
		return secondLastName;
	}

	public void setSecondLastName(String secondLastName) {
		this.secondLastName = secondLastName;
	}

	public String getSecondName() {
		return secondName;
	}

	public void setSecondName(String secondName) {
		this.secondName = secondName;
	}

	public String getStateId() {
		return stateId;
	}

	public void setStateId(String stateId) {
		this.stateId = stateId;
	}

	@Override
	public String toString() {
		return "Recipient [address=" + address + ", address2=" + address2 + ", location=" + location + ", cityId=" + cityId + ", firstName=" + firstName + ", middleName=" + middleName + ", recipientuuid=" + recipientuuid + ", lastName=" + lastName + ", phone1=" + phone1 + ", secondLastName=" + secondLastName + ", secondName=" + secondName
				+ ", stateId=" + stateId + "]";
	}

}
