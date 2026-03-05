package com.api.remitGuru.webapi.entity;

public class UserDataListRequestDTO extends RemitAPIRequestDTO {

	private String favouriteFlag;
	private String startIndex;
	private String recordsPerRequest;
	private String search;
	private String keyword;
	private String statusFlag;
	private String countryCode;
	private String currencyCode;
	private String receiverModeCode;
	private String invoiceId;
	private String category;
	private String idFor;
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String isActive;
	private String typeOfDocument;
	private String userRefIdInfo;
	private String recvNickName;
	private String source;
	private String accountNumber;
	private String accHolderName;
	private String loginId;
	

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getAccHolderName() {
		return accHolderName;
	}

	public void setAccHolderName(String accHolderName) {
		this.accHolderName = accHolderName;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getRecvNickName() {
		return recvNickName;
	}

	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}

	public String getUserRefIdInfo() {
		return userRefIdInfo;
	}

	public void setUserRefIdInfo(String userRefIdInfo) {
		this.userRefIdInfo = userRefIdInfo;
	}

	public String getTypeOfDocument() {
		return typeOfDocument;
	}

	public void setTypeOfDocument(String typeOfDocument) {
		this.typeOfDocument = typeOfDocument;
	}


	public String getFavouriteFlag() {
		return favouriteFlag;
	}

	public String getIsActive() {
		return isActive;
	}

	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}

	public void setFavouriteFlag(String favouriteFlag) {
		this.favouriteFlag = favouriteFlag;
	}

	public String getStartIndex() {
		return startIndex;
	}

	public void setStartIndex(String startIndex) {
		this.startIndex = startIndex;
	}

	public String getRecordsPerRequest() {
		return recordsPerRequest;
	}

	public void setRecordsPerRequest(String recordsPerRequest) {
		this.recordsPerRequest = recordsPerRequest;
	}

	public String getSearch() {
		return search;
	}

	public void setSearch(String search) {
		this.search = search;
	}

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}
	
	
	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}
	public String getStatusFlag() {
		return statusFlag;
	}
	public void setStatusFlag(String statusFlag) {
		this.statusFlag = statusFlag;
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
	
	public String getReceiverModeCode() {
		return receiverModeCode;
	}

	public void setReceiverModeCode(String receiverModeCode) {
		this.receiverModeCode = receiverModeCode;
	}
	public String getInvoiceId() {
		return invoiceId;
	}
	public void setInvoiceId(String invoiceId) {
		this.invoiceId = invoiceId;
	}
	
	public String getIdFor() {
		return idFor;
	}

	public void setIdFor(String idFor) {
		this.idFor = idFor;
	}

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}

	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	@Override
	public String toString() {
		return "UserDataListRequestDTO [favouriteFlag=" + favouriteFlag + ", startIndex=" + startIndex
				+ ", recordsPerRequest=" + recordsPerRequest + ", search=" + search + ", keyword=" + keyword
				+ ", statusFlag=" + statusFlag + ", countryCode=" + countryCode + ", currencyCode=" + currencyCode
				+ ", receiverModeCode=" + receiverModeCode + ", invoiceId=" + invoiceId + ", category=" + category
				+ ", idFor=" + idFor + ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode
				+ ", isActive=" + isActive + ", typeOfDocument=" + typeOfDocument + ", userRefIdInfo=" + userRefIdInfo
				+ ", recvNickName=" + recvNickName + ", accountNumber=" + accountNumber + ", accHolderName=" + accHolderName
				+ ", loginId=" + loginId
				+ "]";
	}

	
	 
	
}
