package com.api.remitGuru.webapi.entity;

import javax.validation.Valid;

public class UserRiskQuestainaireRequestDTO extends RemitAPIRequestDTO {

	@Valid  //child class validation kicks in
	UserRiskQuestions[] questionData;
	
	public UserRiskQuestainaireRequestDTO() {
	}

	public UserRiskQuestions[] getQuestionData() {
		return questionData;
	}

	public void setQuestionData(UserRiskQuestions[] questionData) {
		this.questionData = questionData;
	}
	
}