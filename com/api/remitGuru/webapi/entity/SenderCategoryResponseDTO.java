package com.api.remitGuru.webapi.entity;

public class SenderCategoryResponseDTO extends RemitAPIResponseDTO {
	
	private String categoryId;
	private String categoryName;
	
	public String getCategoryId() {
		return categoryId;
	}
	public void setCategoryId(String categoryId) {
		this.categoryId = categoryId;
	}
	public String getCategoryName() {
		return categoryName;
	}
	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}
	
	@Override
	public String toString() {
		return "SenderCategoryResponseDTO [categoryId=" + categoryId + ", categoryName=" + categoryName + "]";
	}	
}
