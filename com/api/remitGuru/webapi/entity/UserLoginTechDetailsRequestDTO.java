package com.api.remitGuru.webapi.entity;

public class UserLoginTechDetailsRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String countryName;
	private String region;
	private String city;
	private String latitude;
	private String longitude;
	private String zipcode;
	private String timeZone;
	private String ispName;
	private String domainName;
	private String netspeed;
	private String iddCode;
	private String areaCode;
	
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getCountryName() {
		return countryName;
	}
	public void setCountryName(String countryName) {
		this.countryName = countryName;
	}
	public String getRegion() {
		return region;
	}
	public void setRegion(String region) {
		this.region = region;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getLatitude() {
		return latitude;
	}
	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}
	public String getLongitude() {
		return longitude;
	}
	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}
	public String getZipcode() {
		return zipcode;
	}
	public void setZipcode(String zipcode) {
		this.zipcode = zipcode;
	}
	public String getTimeZone() {
		return timeZone;
	}
	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}
	public String getIspName() {
		return ispName;
	}
	public void setIspName(String ispName) {
		this.ispName = ispName;
	}
	public String getDomainName() {
		return domainName;
	}
	public void setDomainName(String domainName) {
		this.domainName = domainName;
	}
	public String getNetspeed() {
		return netspeed;
	}
	public void setNetspeed(String netspeed) {
		this.netspeed = netspeed;
	}
	public String getIddCode() {
		return iddCode;
	}
	public void setIddCode(String iddCode) {
		this.iddCode = iddCode;
	}
	public String getAreaCode() {
		return areaCode;
	}
	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}
	
	@Override
	public String toString() {
		return "UserLoginTechDetailsRequestDTO [countryCode=" + countryCode + ", countryName=" + countryName
				+ ", region=" + region + ", city=" + city + ", latitude=" + latitude + ", longitude=" + longitude
				+ ", zipcode=" + zipcode + ", timeZone=" + timeZone + ", ispName=" + ispName + ", domainName="
				+ domainName + ", netspeed=" + netspeed + ", iddCode=" + iddCode + ", areaCode=" + areaCode + "]";
	}
	
}
