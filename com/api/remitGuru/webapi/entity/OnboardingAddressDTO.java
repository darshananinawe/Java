package com.api.remitGuru.webapi.entity;

public class OnboardingAddressDTO {

	    private String addressProofDocName;
	    private String addressProofDocNo;
	    private String houseNo;
	    private String premiseName;
	    private String streetNo;
	    private String streetName;
	    private String locality;
	    private String country;
	    private String countryCode;
	    private String city;
	    private String state;
	    private String cityCode;
	    private String stateCode;
	    private String pincode;
		
		public String getAddressProofDocName() {
			return addressProofDocName;
		}
		public void setAddressProofDocName(String addressProofDocName) {
			this.addressProofDocName = addressProofDocName;
		}
		public String getAddressProofDocNo() {
			return addressProofDocNo;
		}
		public void setAddressProofDocNo(String addressProofDocNo) {
			this.addressProofDocNo = addressProofDocNo;
		}
		public String getHouseNo() {
			return houseNo;
		}
		public void setHouseNo(String houseNo) {
			this.houseNo = houseNo;
		}
		public String getPremiseName() {
			return premiseName;
		}
		public void setPremiseName(String premiseName) {
			this.premiseName = premiseName;
		}
		public String getStreetNo() {
			return streetNo;
		}
		public void setStreetNo(String streetNo) {
			this.streetNo = streetNo;
		}
		public String getStreetName() {
			return streetName;
		}
		public void setStreetName(String streetName) {
			this.streetName = streetName;
		}
		public String getLocality() {
			return locality;
		}
		public void setLocality(String locality) {
			this.locality = locality;
		}
		public String getCountry() {
			return country;
		}
		public void setCountry(String country) {
			this.country = country;
		}
		public String getCountryCode() {
			return countryCode;
		}
		public void setCountryCode(String countryCode) {
			this.countryCode = countryCode;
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
		public String getCityCode() {
			return cityCode;
		}
		public void setCityCode(String cityCode) {
			this.cityCode = cityCode;
		}
		public String getStateCode() {
			return stateCode;
		}
		public void setStateCode(String stateCode) {
			this.stateCode = stateCode;
		}
		public String getPincode() {
			return pincode;
		}
		public void setPincode(String pincode) {
			this.pincode = pincode;
		}
		
		@Override
		public String toString() {
			return "OnboardingAddressDTO [addressProofDocName=" + addressProofDocName + ", addressProofDocNo="
					+ addressProofDocNo + ", houseNo=" + houseNo + ", premiseName=" + premiseName + ", streetNo="
					+ streetNo + ", streetName=" + streetName + ", locality=" + locality + ", country=" + country
					+ ", countryCode=" + countryCode + ", city=" + city + ", state=" + state + ", cityCode=" + cityCode
					+ ", stateCode=" + stateCode + ", pincode=" + pincode + "]";
		}

	}


