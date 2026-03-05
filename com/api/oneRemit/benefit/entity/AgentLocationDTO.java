package com.api.oneRemit.benefit.entity;

public class AgentLocationDTO {
	

    String locationCode;
    String locationName;
    String cashPickUpAddress;

	public String getLocationCode() {
		return locationCode;
	}

	public void setLocationCode(String locationCode) {
		this.locationCode = locationCode;
	}

	public String getLocationName() {
		return locationName;
	}

	public void setLocationName(String locationName) {
		this.locationName = locationName;
	}

	public String getCashPickUpAddress() {
		return cashPickUpAddress;
	}

	public void setCashPickUpAddress(String cashPickUpAddress) {
		this.cashPickUpAddress = cashPickUpAddress;
	}

	@Override
	public String toString() {
		return "agenLocationDTO [locationCode=" + locationCode + ", locationName=" + locationName
				+ ", cashPickUpAddress=" + cashPickUpAddress + "]";
	}
	
	
	


}
