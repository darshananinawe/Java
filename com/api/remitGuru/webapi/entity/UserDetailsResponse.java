package com.api.remitGuru.webapi.entity;

import java.util.HashMap;
import java.util.Map;

public class UserDetailsResponse extends RemitAPIResponseDTO {
	Map<String, String> userDetails = new HashMap<>();

	public UserDetailsResponse() {
	}

	public Map<String, String> getUserDetails() {
		return userDetails;
	}

	public void setUserDetails(Map<String, String> userDetails) {
		this.userDetails = userDetails;
	}

	@Override
	public String toString() {
		return "UserDetailsResponse [userDetails=" + userDetails + "]";
	}

}