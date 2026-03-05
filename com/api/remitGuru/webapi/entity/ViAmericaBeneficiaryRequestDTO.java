package com.api.remitGuru.webapi.entity;

public class ViAmericaBeneficiaryRequestDTO extends RemitAPIRequestDTO {

	private String viaIdToken;
	private String loginId;

	private String name;
	private String lastName;
	private String secondLastName;
	private String phone;
	private String birthDate;
	private String addressLine1;
	private String addressLine2;
	private String countryId;
	private String stateId;
	private String cityName;
	private String nickName;
	private boolean isFavorite;

	private String routingNumber;
	private String accountNumber;
	private String accountType;

	private String recipientuuid;// idRecipient;
	private String idSenderGlobal;// sender id;
	private String receiverCountry;
	private String relationship;
	private String intendedUseFounds; //purpose

	public String getViaIdToken() {
		return viaIdToken;
	}

	public void setViaIdToken(String viaIdToken) {
		this.viaIdToken = viaIdToken;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getSecondLastName() {
		return secondLastName;
	}

	public void setSecondLastName(String secondLastName) {
		this.secondLastName = secondLastName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getBirthDate() {
		return birthDate;
	}

	public void setBirthDate(String birthDate) {
		this.birthDate = birthDate;
	}

	public String getAddressLine1() {
		return addressLine1;
	}

	public void setAddressLine1(String addressLine1) {
		this.addressLine1 = addressLine1;
	}

	public String getAddressLine2() {
		return addressLine2;
	}

	public void setAddressLine2(String addressLine2) {
		this.addressLine2 = addressLine2;
	}

	public String getCountryId() {
		return countryId;
	}

	public void setCountryId(String countryId) {
		this.countryId = countryId;
	}

	public String getStateId() {
		return stateId;
	}

	public void setStateId(String stateId) {
		this.stateId = stateId;
	}

	public String getCityName() {
		return cityName;
	}

	public void setCityName(String cityName) {
		this.cityName = cityName;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}

	public boolean isFavorite() {
		return isFavorite;
	}

	public void setFavorite(boolean isFavorite) {
		this.isFavorite = isFavorite;
	}

	public String getRoutingNumber() {
		return routingNumber;
	}

	public void setRoutingNumber(String routingNumber) {
		this.routingNumber = routingNumber;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public String getRecipientuuid() {
		return recipientuuid;
	}

	public void setRecipientuuid(String recipientuuid) {
		this.recipientuuid = recipientuuid;
	}

	public String getIdSenderGlobal() {
		return idSenderGlobal;
	}

	public void setIdSenderGlobal(String idSenderGlobal) {
		this.idSenderGlobal = idSenderGlobal;
	}
	
	public String getReceiverCountry() {
		return receiverCountry;
	}

	public void setReceiverCountry(String receiverCountry) {
		this.receiverCountry = receiverCountry;
	}

	public String getRelationship() {
		return relationship;
	}

	public void setRelationship(String relationship) {
		this.relationship = relationship;
	}

	public String getIntendedUseFounds() {
		return intendedUseFounds;
	}

	public void setIntendedUseFounds(String intendedUseFounds) {
		this.intendedUseFounds = intendedUseFounds;
	}

	@Override
	public String toString() {
		return "ViAmericaBeneficiaryRequestDTO [viaIdToken=" + viaIdToken + ", loginId=" + loginId + ", name=" + name + ", lastName=" + lastName + ", secondLastName=" + secondLastName + ", phone=" + phone + ", birthDate=" + birthDate + ", addressLine1=" + addressLine1 + ", addressLine2=" + addressLine2 + ", countryId=" + countryId + ", stateId="
				+ stateId + ", cityName=" + cityName + ", nickName=" + nickName + ", isFavorite=" + isFavorite + ", routingNumber=" + routingNumber + ", accountNumber=" + accountNumber + ", accountType=" + accountType + ", recipientuuid=" + recipientuuid + ", idSenderGlobal=" + idSenderGlobal + ", receiverCountry=" + receiverCountry + ", relationship=" + relationship + ", intendedUseFounds=" + intendedUseFounds + "]";
	}

}
