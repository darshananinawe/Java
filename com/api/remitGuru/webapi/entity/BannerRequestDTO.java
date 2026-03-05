package com.api.remitGuru.webapi.entity;

public class BannerRequestDTO extends RemitAPIRequestDTO {

	private String countryCode;
	private String position;
	
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	
	@Override
	public String toString() {
		return "BannerRequestDTO [countryCode=" + countryCode + ", position=" + position + ", getCountryCode()="
				+ getCountryCode() + ", getPosition()=" + getPosition() + ", getRequestId()=" + getRequestId()
				+ ", getRequestType()=" + getRequestType() + ", getChannelId()=" + getChannelId() + ", getClientId()="
				+ getClientId() + ", getGroupId()=" + getGroupId() + ", getSessionId()=" + getSessionId()
				+ ", getIpAddress()=" + getIpAddress() + ", getUserId()=" + getUserId() + ", getRemitRequestId()="
				+ getRemitRequestId() + ", getWebName()=" + getWebName() + ", getDataFormat()=" + getDataFormat()
				+ ", getSendCountry()=" + getSendCountry() + ", toString()=" + super.toString() + ", getClass()="
				+ getClass() + ", hashCode()=" + hashCode() + "]";
	}		
}
