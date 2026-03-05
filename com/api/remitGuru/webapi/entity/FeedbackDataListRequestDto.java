package com.api.remitGuru.webapi.entity;

import com.api.remitGuru.webapi.validation.constraints.UpperCase;

public class FeedbackDataListRequestDto extends RemitAPIRequestDTO {

	@UpperCase
	private String screenType;
	
	@UpperCase
	private String rating;
	
	
	public String getScreenType() {
		return screenType;
	}
	public void setScreenType(String screenType) {
		this.screenType = screenType;
	}
	public String getRating() {
		return rating;
	}
	public void setRating(String rating) {
		this.rating = rating;
	}
	
	@Override
	public String toString() {
		return "FeedbackDataListRequestDto [screenType=" + screenType + ", rating=" + rating + "]";
	}
}
