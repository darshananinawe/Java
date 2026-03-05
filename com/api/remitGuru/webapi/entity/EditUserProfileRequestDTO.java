package com.api.remitGuru.webapi.entity;

public class EditUserProfileRequestDTO extends RemitAPIRequestDTO {
	
	private String dob;
	private String firstName;
	private String lastName;
	
	public String getDob() {
		return dob;
	}
	public void setDob(String dob) {
		this.dob = dob;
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
	
	@Override
	public String toString() {
		return "EditUserProfileRequestDTO [dob=" + dob + ", firstName=" + firstName + ", lastName=" + lastName + "]";
	}
	
	

	
}
