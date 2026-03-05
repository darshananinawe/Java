package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.NotNull;

public class UserFeedbackQuestions {

	@NotNull
	String optionType;
	String feedbackQuestionId;
	String feedbackQuestion;
	UserFeedbackAnswer[] answerData;
	UserFeedbackAnswer[] optionData;
	
	public UserFeedbackQuestions() {
	}

	public String getFeedbackQuestionId() {
		return feedbackQuestionId;
	}

	public void setFeedbackQuestionId(String feedbackQuestionId) {
		this.feedbackQuestionId = feedbackQuestionId;
	}

	public String getOptionType() {
		return optionType;
	}

	public void setOptionType(String optionType) {
		this.optionType = optionType;
	}

	public String getFeedbackQuestion() {
		return feedbackQuestion;
	}

	public void setFeedbackQuestion(String feedbackQuestion) {
		this.feedbackQuestion = feedbackQuestion;
	}

	public UserFeedbackAnswer[] getAnswerData() {
		return answerData;
	}

	public void setAnswerData(UserFeedbackAnswer[] answerData) {
		this.answerData = answerData;
	}

	public UserFeedbackAnswer[] getOptionData() {
		return optionData;
	}

	public void setOptionData(UserFeedbackAnswer[] optionData) {
		this.optionData = optionData;
	}
	
}
