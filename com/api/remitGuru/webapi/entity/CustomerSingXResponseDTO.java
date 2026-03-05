package com.api.remitGuru.webapi.entity;

public class CustomerSingXResponseDTO extends RemitAPIResponseDTO
{
	private String dob;
	private String country;
	private String idNumber;
	
	public String getDob() {
		return dob;
	}
	public void setDob(String dob) {
		this.dob = dob;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getIdNumber() {
		return idNumber;
	}
	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}
	
	@Override
	public String toString() {
		return "CustomerSingXResponseDTO [dob=" + dob + ", country=" + country + ", idNumber=" + idNumber + "]";
	}
}
