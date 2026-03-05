package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class UserRiskCalcResponseDTO extends RemitAPIResponseDTO {

	private String riskRating;
	private ArrayList<?> questionData;
	private String hasNext;
	private String riskScore;
	
	public String getRiskRating() {
		return riskRating;
	}
	public void setRiskRating(String riskRating) {
		this.riskRating = riskRating;
	}
	public ArrayList<?> getQuestionData() {
		return questionData;
	}
	public void setQuestionData(ArrayList<?> questionData) {
		this.questionData = questionData;
	}
	public String getHasNext() {
		return hasNext;
	}
	public void setHasNext(String hasNext) {
		this.hasNext = hasNext;
	}
	public String getRiskScore() {
		return riskScore;
	}
	public void setRiskScore(String riskScore) {
		this.riskScore = riskScore;
	}
	
	@Override
	public String toString() {
		return "UserRiskCalcResponseDTO [riskRating=" + riskRating + ", questionData=" + questionData + ", hasNext="
				+ hasNext + ", riskScore=" + riskScore + "]";
	}	

}
