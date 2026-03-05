package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class UserFeedBackFlagRequestDTO extends RemitAPIRequestDTO {
	

	@UpperCase
	private String screenType;
	
	private String isFeedbackSkipped; 
	private String isSurveySkipped; 
	

	public String getIsSurveySkipped() {
		return isSurveySkipped;
	}

	public void setIsSurveySkipped(String isSurveySkipped) {
		this.isSurveySkipped = isSurveySkipped;
	}

	public String getIsFeedbackSkipped() {
		return isFeedbackSkipped;
	}

	public void setIsFeedbackSkipped(String isFeedbackSkipped) {
		this.isFeedbackSkipped = isFeedbackSkipped;
	}

	public String getScreenType() {
		return screenType;
	}

	public void setScreenType(String screenType) {
		this.screenType = screenType;
	}
	
	@Override
	public String toString() {
		return "UserFeedBackFlagRequestDTO [screenType=" + screenType + "isFeedbackSkipped="+isFeedbackSkipped   +  "isSurveySkipped="+isSurveySkipped + "]";
	
	}
}
