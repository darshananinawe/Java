package com.api.remitGuru.webapi.entity;

public class UserFeedBackFlagResponseDTO extends RemitAPIResponseDTO {

	private String feedbackFlag;
	private String surveyFlag;
	private String prevRating;
	
	
	public String getPrevRating() {
		return prevRating;
	}

	public void setPrevRating(String prevRating) {
		this.prevRating = prevRating;
	}

	public String getSurveyFlag() {
		return surveyFlag;
	}

	public void setSurveyFlag(String surveyFlag) {
		this.surveyFlag = surveyFlag;
	}


	public String getFeedbackFlag() {
		return feedbackFlag;
	}

	public void setFeedbackFlag(String feedbackFlag) {
		this.feedbackFlag = feedbackFlag;
	}

	@Override
	public String toString() {
		return "UserFeedBackFlagResponseDTO [feedbackFlag=" + feedbackFlag +"surveyFlag= "+surveyFlag +"prevRating= "+prevRating + "]";
	}
}
