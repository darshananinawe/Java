package com.api.remitGuru.webapi.entity;

public class CustomerRiskLimitRequest {

	String requestId;
	String requestType;
	String channelId;
	String clientId;
	String groupId;
	String sessionId;
	String ipAddress;
	String pep;
	String customerisNewOrExisting;
	String productType;
	String deliveryChannel;
	String jurisdiction;
	String customerTenure;
	String atleastOneICICIBene;
	String atleastOneNonICICIBene;
	String occupation;
	String txnVolume;
	String txnCount;
	String income;
	public String getRequestId() {
		return requestId;
	}
	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}
	public String getRequestType() {
		return requestType;
	}
	public void setRequestType(String requestType) {
		this.requestType = requestType;
	}
	public String getChannelId() {
		return channelId;
	}
	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}
	public String getClientId() {
		return clientId;
	}
	public void setClientId(String clientId) {
		this.clientId = clientId;
	}
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	public String getIpAddress() {
		return ipAddress;
	}
	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}
	public String getPep() {
		return pep;
	}
	public void setPep(String pep) {
		this.pep = pep;
	}
	public String getCustomerisNewOrExisting() {
		return customerisNewOrExisting;
	}
	public void setCustomerisNewOrExisting(String customerisNewOrExisting) {
		this.customerisNewOrExisting = customerisNewOrExisting;
	}
	public String getProductType() {
		return productType;
	}
	public void setProductType(String productType) {
		this.productType = productType;
	}
	public String getDeliveryChannel() {
		return deliveryChannel;
	}
	public void setDeliveryChannel(String deliveryChannel) {
		this.deliveryChannel = deliveryChannel;
	}
	public String getJurisdiction() {
		return jurisdiction;
	}
	public void setJurisdiction(String jurisdiction) {
		this.jurisdiction = jurisdiction;
	}
	public String getCustomerTenure() {
		return customerTenure;
	}
	public void setCustomerTenure(String customerTenure) {
		this.customerTenure = customerTenure;
	}
	public String getAtleastOneICICIBene() {
		return atleastOneICICIBene;
	}
	public void setAtleastOneICICIBene(String atleastOneICICIBene) {
		this.atleastOneICICIBene = atleastOneICICIBene;
	}
	public String getAtleastOneNonICICIBene() {
		return atleastOneNonICICIBene;
	}
	public void setAtleastOneNonICICIBene(String atleastOneNonICICIBene) {
		this.atleastOneNonICICIBene = atleastOneNonICICIBene;
	}
	public String getOccupation() {
		return occupation;
	}
	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}
	public String getTxnVolume() {
		return txnVolume;
	}
	public void setTxnVolume(String txnVolume) {
		this.txnVolume = txnVolume;
	}
	public String getTxnCount() {
		return txnCount;
	}
	public void setTxnCount(String txnCount) {
		this.txnCount = txnCount;
	}
	public String getIncome() {
		return income;
	}
	public void setIncome(String income) {
		this.income = income;
	}
	
	@Override
	public String toString() {
		return "customerRiskLimitRequest [requestId=" + requestId + ", requestType=" + requestType + ", channelId="
				+ channelId + ", clientId=" + clientId + ", groupId=" + groupId + ", sessionId=" + sessionId
				+ ", ipAddress=" + ipAddress + ", pep=" + pep + ", customerisNewOrExisting=" + customerisNewOrExisting
				+ ", productType=" + productType + ", deliveryChannel=" + deliveryChannel + ", jurisdiction="
				+ jurisdiction + ", customerTenure=" + customerTenure + ", atleastOneICICIBene=" + atleastOneICICIBene
				+ ", atleastOneNonICICIBene=" + atleastOneNonICICIBene + ", occupation=" + occupation + ", txnVolume="
				+ txnVolume + ", txnCount=" + txnCount + ", income=" + income + "]";
	}
}
