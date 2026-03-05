package com.api.remitGuru.webapi.entity;

public class UserFeedBackRequestDTO extends RemitAPIRequestDTO {
	
	private String question1;	
	private String rating;
	private String difficultToTransact;
	private String appIsSlow;
	private String tatRelated;
	private String chargesRelated;
	private String ratesRequired;
	private String others;
	private String comments;
	
	public String getQuestion1() {
		return question1;
	}

	public void setQuestion1(String question1) {
		this.question1 = question1;
	}

	public String getRating() {
		return rating;
	}

	public void setRating(String rating) {
		this.rating = rating;
	}

	public String getDifficultToTransact() {
		return difficultToTransact;
	}

	public void setDifficultToTransact(String difficultToTransact) {
		this.difficultToTransact = difficultToTransact;
	}

	public String getAppIsSlow() {
		return appIsSlow;
	}

	public void setAppIsSlow(String appIsSlow) {
		this.appIsSlow = appIsSlow;
	}

	public String getTatRelated() {
		return tatRelated;
	}

	public void setTatRelated(String tatRelated) {
		this.tatRelated = tatRelated;
	}

	public String getChargesRelated() {
		return chargesRelated;
	}

	public void setChargesRelated(String chargesRelated) {
		this.chargesRelated = chargesRelated;
	}

	public String getRatesRequired() {
		return ratesRequired;
	}

	public void setRatesRequired(String ratesRequired) {
		this.ratesRequired = ratesRequired;
	}

	public String getOthers() {
		return others;
	}

	public void setOthers(String others) {
		this.others = others;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	@Override
	public String toString() {
		return "UserFeedBackRequestDTO [question1=" + question1 + ", rating=" + rating + ", difficultToTransact="
				+ difficultToTransact + ", appIsSlow=" + appIsSlow + ", tatRelated=" + tatRelated + ", chargesRelated="
				+ chargesRelated + ", ratesRequired=" + ratesRequired + ", others=" + others + ", comments=" + comments
				+ "]";
	}	
}
