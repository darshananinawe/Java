package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class GetNationalitiesDTO {

	@Mandatory(message = "nationalities is mandatory field")
    String nationalities;
	

	public String getNationalities() {
		return nationalities;
	}
	public void setNationalities(String nationalities) {
		this.nationalities = nationalities;
	}
	
	
	
	

}
