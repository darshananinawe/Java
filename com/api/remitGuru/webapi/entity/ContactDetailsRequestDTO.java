package com.api.remitGuru.webapi.entity;

public class ContactDetailsRequestDTO extends RemitAPIRequestDTO {
	
	private String fullName;
	private String emailId;
	private String mobilePhoneCode;
	private String mobileNo;
	private String countryCode;
	private String LoginId;
	private String comments;
	private String category;
	private String identifier;
	private String pageFrom;
	private String userId;
	private String rating;
	
	public String getLoginId() {
		return LoginId;
	}

	public void setLoginId(String loginId) {
		LoginId = loginId;
	}
	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	
	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}
	
	public String getCategory() {
		return category;
	}
	
	public void setCategory(String category) {
		this.category = category;
	}
	
	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getMobilePhoneCode() {
		return mobilePhoneCode;
	}

	public void setMobilePhoneCode(String mobilePhoneCode) {
		this.mobilePhoneCode = mobilePhoneCode;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	
	public String getIdentifier() {
		return identifier;
	}

	public void setIdentifier(String identifier) {
		this.identifier = identifier;
	}
	
	public String getPageFrom() {
		return pageFrom;
	}

	public void setPageFrom(String pageFrom) {
		this.pageFrom = pageFrom;
	}
	
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
	
	public String getRating() {
		return rating;
	}

	public void setRating(String rating) {
		this.rating = rating;
	}
	
	@Override
	public String toString() {
		return "ContactDetailsRequestDTO [LoginId=" + LoginId + ", fullName=" + fullName + ","
				+ ", comments=" + comments + "," + ", category=" + category +","
				+ " emailId=" + emailId + ", mobilePhoneCode=" + mobilePhoneCode + ", mobileNo=" + mobileNo
				+ ", countryCode=" + countryCode + ", identifier=" + identifier + ", pageFrom=" + pageFrom + ", "
						+ "userId=" + userId + ", rating=" + rating + ",]";
	}

}
