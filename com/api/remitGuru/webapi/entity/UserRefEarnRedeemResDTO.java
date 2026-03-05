package com.api.remitGuru.webapi.entity;

public class UserRefEarnRedeemResDTO extends RemitAPIResponseDTO {


	private String totalCreditApplicable;
	private String totalRedeemed;
	private String totalRedeemableCredit;
	private String redeemBalence;
	public String getTotalCreditApplicable() {
		return totalCreditApplicable;
	}
	public void setTotalCreditApplicable(String totalCreditApplicable) {
		this.totalCreditApplicable = totalCreditApplicable;
	}
	public String getTotalRedeemed() {
		return totalRedeemed;
	}
	public void setTotalRedeemed(String totalRedeemed) {
		this.totalRedeemed = totalRedeemed;
	}
	public String getTotalRedeemableCredit() {
		return totalRedeemableCredit;
	}
	public void setTotalRedeemableCredit(String totalRedeemableCredit) {
		this.totalRedeemableCredit = totalRedeemableCredit;
	}
	public String getRedeemBalence() {
		return redeemBalence;
	}
	public void setRedeemBalence(String redeemBalence) {
		this.redeemBalence = redeemBalence;
	}
	@Override
	public String toString() {
		return "UserRefEarnRedeemResDTO [totalCreditApplicable=" + totalCreditApplicable + ", totalRedeemed="
				+ totalRedeemed + ", totalRedeemableCredit=" + totalRedeemableCredit + ", redeemBalence="
				+ redeemBalence + "]";
	}
	
	
	
	

	
}
