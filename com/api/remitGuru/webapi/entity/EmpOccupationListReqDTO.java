package com.api.remitGuru.webapi.entity;

public class EmpOccupationListReqDTO extends RemitAPIRequestDTO {

	private String choiceType;
	private String optionLevel;


	public String getOptionLevel() {
		return optionLevel;
	}

	public void setOptionLevel(String optionLevel) {
		this.optionLevel = optionLevel;
	}

	public String getChoiceType() {
		return choiceType;
	}

	public void setChoiceType(String choiceType) {
		this.choiceType = choiceType;
	}

	@Override
	public String toString() {
		return "EmpOccupationListReqDTO [choiceType=" + choiceType + ", optionLevel=" + optionLevel + "]";
	}
	

	
}
