package com.api.remitGuru.webapi.entity;

public class ViAmericaTxnCostDTO extends RemitAPIRequestDTO {

	private String fixFee;
	private String fundingMode;
	private String fundingFee;
	private String originalRate;
	private String otherFees;
	private String percentageFee;
	private String viaTasa;
	private String idDiscount;
	private String discountValue;

	public String getFixFee() {
		return fixFee;
	}

	public void setFixFee(String fixFee) {
		this.fixFee = fixFee;
	}

	public String getFundingMode() {
		return fundingMode;
	}

	public void setFundingMode(String fundingMode) {
		this.fundingMode = fundingMode;
	}

	public String getFundingFee() {
		return fundingFee;
	}

	public void setFundingFee(String fundingFee) {
		this.fundingFee = fundingFee;
	}

	public String getOriginalRate() {
		return originalRate;
	}

	public void setOriginalRate(String originalRate) {
		this.originalRate = originalRate;
	}

	public String getOtherFees() {
		return otherFees;
	}

	public void setOtherFees(String otherFees) {
		this.otherFees = otherFees;
	}

	public String getPercentageFee() {
		return percentageFee;
	}

	public void setPercentageFee(String percentageFee) {
		this.percentageFee = percentageFee;
	}

	public String getViaTasa() {
		return viaTasa;
	}

	public void setViaTasa(String viaTasa) {
		this.viaTasa = viaTasa;
	}

	public String getIdDiscount() {
		return idDiscount;
	}

	public void setIdDiscount(String idDiscount) {
		this.idDiscount = idDiscount;
	}

	public String getDiscountValue() {
		return discountValue;
	}

	public void setDiscountValue(String discountValue) {
		this.discountValue = discountValue;
	}

	@Override
	public String toString() {
		return "Costs [fixFee=" + fixFee + ", fundingMode=" + fundingMode + ", fundingFee=" + fundingFee + ", originalRate=" + originalRate + ", otherFees=" + otherFees + ", percentageFee=" + percentageFee + ", viaTasa=" + viaTasa + ", idDiscount=" + idDiscount + ", discountValue=" + discountValue + "]";
	}

}
