package com.api.remitGuru.webapi.entity;

import java.util.ArrayList;

public class FeedbackDataResponseDTO extends RemitAPIResponseDTO {
	
	private int fdId;
	
	private String promoId;
	
	private String textToDisp1;
	
	private String textToDisp2;
	
	private ArrayList<?> questionData;
	
	public int getFdId() {
		return fdId;
	}
	public void setFdId(int fdId) {
		this.fdId = fdId;
	}
	public String getTextToDisp1() {
		return textToDisp1;
	}
	public void setTextToDisp1(String textToDisp1) {
		this.textToDisp1 = textToDisp1;
	}
	
	public String getTextToDisp2() {
		return textToDisp2;
	}
	public void setTextToDisp2(String textToDisp2) {
		this.textToDisp2 = textToDisp2;
	}
	
	public ArrayList<?> getQuestionData() {
		return questionData;
	}
	public void setQuestionData(ArrayList<?> questionData) {
		this.questionData = questionData;
	}
	public String getPromoId() {
		return promoId;
	}
	public void setPromoId(String promoId) {
		this.promoId = promoId;
	}
	
	@Override
	public String toString() {
		return "FeedbackDataResponseDTO [fdId=" + fdId + ", promoId=" + promoId + ", textToDisp1=" + textToDisp1
				+ ", textToDisp2=" + textToDisp2 + ", questionData=" + questionData + "]";
	}	

}
