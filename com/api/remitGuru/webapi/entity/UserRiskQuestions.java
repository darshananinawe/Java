package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;

public class UserRiskQuestions {

	@NotNull
	String riskQuestionId;
	String optionType;
	String riskQuestion;
	UserRiskAnswer[] answerData;
	UserRiskAnswer[] optionData;
	
	public UserRiskQuestions() {
	}
	public String getRiskQuestionId() {
		return riskQuestionId;
	}
	public void setRiskQuestionId(String riskQuestionId) {
		this.riskQuestionId = riskQuestionId;
	}
	public String getOptionType() {
		return optionType;
	}
	public void setOptionType(String optionType) {
		this.optionType = optionType;
	}
	public String getRiskQuestion() {
		return riskQuestion;
	}
	public void setRiskQuestion(String riskQuestion) {
		this.riskQuestion = riskQuestion;
	}
	public UserRiskAnswer[] getAnswerData() {
		return answerData;
	}
	public void setAnswerData(UserRiskAnswer[] answerData) {
		this.answerData = answerData;
	}
	public UserRiskAnswer[] getOptionData() {
		return optionData;
	}
	public void setOptionData(UserRiskAnswer[] optionData) {
		this.optionData = optionData;
	}
}
