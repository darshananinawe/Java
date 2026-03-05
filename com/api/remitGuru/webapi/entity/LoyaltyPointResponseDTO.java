package com.api.remitGuru.webapi.entity;

public class LoyaltyPointResponseDTO extends RemitAPIResponseDTO  {
	
	private String totalPointsBalance;
	private String loyaltyRank;
	private String loyaltyCategory;
	private String loyaltyCurrencyWorth;
	
	public String getTotalPointsBalance() {
		return totalPointsBalance;
	}
	public void setTotalPointsBalance(String totalPointsBalance) {
		this.totalPointsBalance = totalPointsBalance;
	}
	public String getLoyaltyRank() {
		return loyaltyRank;
	}
	public void setLoyaltyRank(String loyaltyRank) {
		this.loyaltyRank = loyaltyRank;
	}
	public String getLoyaltyCategory() {
		return loyaltyCategory;
	}
	public void setLoyaltyCategory(String loyaltyCategory) {
		this.loyaltyCategory = loyaltyCategory;
	}
	public String getLoyaltyCurrencyWorth() {
		return loyaltyCurrencyWorth;
	}
	public void setLoyaltyCurrencyWorth(String loyaltyCurrencyWorth) {
		this.loyaltyCurrencyWorth = loyaltyCurrencyWorth;
	}
	
	@Override
	public String toString() {
		return "LoyaltyPointResponseDTO [totalPointsBalance=" + totalPointsBalance + ", loyaltyRank=" + loyaltyRank
				+ ", loyaltyCategory=" + loyaltyCategory + ", loyaltyCurrencyWorth=" + loyaltyCurrencyWorth + "]";
	}
}
