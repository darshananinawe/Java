package com.api.remitGuru.webapi.entity;

import javax.validation.Valid;

public class UserFeedbackQuestionnaireRequestDTO extends RemitAPIRequestDTO {

	@Valid  //child class validation kicks in
	
	private String fdId;
	public String getFdId() {
		return fdId;
	}

	public void setFdId(String fdId) {
		this.fdId = fdId;
	}

	UserFeedbackQuestions[] questionData;
	
	public UserFeedbackQuestionnaireRequestDTO() {
	}

	public UserFeedbackQuestions[] getQuestionData() {
		return questionData;
	}

	public void setQuestionData(UserFeedbackQuestions[] questionData) {
		this.questionData = questionData;
	}
	
}