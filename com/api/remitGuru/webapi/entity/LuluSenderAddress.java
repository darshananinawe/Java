package com.api.remitGuru.webapi.entity;

public class LuluSenderAddress {
	private String addressType;
	private String buildingNumber;
	private String streetName;
	private String addressLine;
	private String countryCode;
	private String countrySubdivision;
	private String townName;
	private String postCode;

	public String getAddressType() {
		return addressType;
	}

	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}

	public String getBuildingNumber() {
		return buildingNumber;
	}

	public void setBuildingNumber(String buildingNumber) {
		this.buildingNumber = buildingNumber;
	}

	public String getStreetName() {
		return streetName;
	}

	public void setStreetName(String streetName) {
		this.streetName = streetName;
	}

	public String getAddressLine() {
		return addressLine;
	}

	public void setAddressLine(String addressLine) {
		this.addressLine = addressLine;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getCountrySubdivision() {
		return countrySubdivision;
	}

	public void setCountrySubdivision(String countrySubdivision) {
		this.countrySubdivision = countrySubdivision;
	}

	public String getTownName() {
		return townName;
	}

	public void setTownName(String townName) {
		this.townName = townName;
	}

	public String getPostCode() {
		return postCode;
	}

	public void setPostCode(String postCode) {
		this.postCode = postCode;
	}

	@Override
	public String toString() {
		return "LuluSenderAddress [addressType=" + addressType + ", buildingNumber=" + buildingNumber + ", streetName=" + streetName + ", addressLine=" + addressLine + ", countryCode=" + countryCode + ", countrySubdivision=" + countrySubdivision + ", townName=" + townName + ", postCode=" + postCode + "]";
	}

}
