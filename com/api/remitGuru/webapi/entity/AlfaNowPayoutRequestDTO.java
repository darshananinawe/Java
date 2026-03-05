package com.api.remitGuru.webapi.entity;

public class AlfaNowPayoutRequestDTO extends RemitAPIRequestDTO {

	private String agentType;
	private String countryCode;
	private String currencyCode;
	private String deliveryMode;
	private String transferType;

	private String limit;
	private String offset;

	// for getting branches
	private String payoutAgentId;

	public String getAgentType() {
		return agentType;
	}

	public void setAgentType(String agentType) {
		this.agentType = agentType;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}

	public String getDeliveryMode() {
		return deliveryMode;
	}

	public void setDeliveryMode(String deliveryMode) {
		this.deliveryMode = deliveryMode;
	}

	public String getTransferType() {
		return transferType;
	}

	public void setTransferType(String transferType) {
		this.transferType = transferType;
	}

	public String getLimit() {
		return limit;
	}

	public void setLimit(String limit) {
		this.limit = limit;
	}

	public String getOffset() {
		return offset;
	}

	public void setOffset(String offset) {
		this.offset = offset;
	}

	public String getPayoutAgentId() {
		return payoutAgentId;
	}

	public void setPayoutAgentId(String payoutAgentId) {
		this.payoutAgentId = payoutAgentId;
	}

	@Override
	public String toString() {
		return "AlfaNowPayoutRequestDTO [agentType=" + agentType + ", countryCode=" + countryCode + ", currencyCode=" + currencyCode + ", deliveryMode=" + deliveryMode + ", transferType=" + transferType + ", limit=" + limit + ", offset=" + offset + ", payoutAgentId=" + payoutAgentId + "]";
	}

}
