package com.api.remitGuru.webapi.entity;

public class PurposeDeclarationRequestDTO extends RemitAPIRequestDTO {

	private String rgtn;
	private String purposeId;
	private String declarationDate;
	private String isNRIAccount;
	private String immovableProperty;
	private String isImmovablePropertyChk;
	private String isDeclarationChk;
	private String isLoanConfirm;
	private String borrower;
	
	public String getIsLoanConfirm() {
		return isLoanConfirm;
	}

	public void setIsLoanConfirm(String isLoanConfirm) {
		this.isLoanConfirm = isLoanConfirm;
	}

	public String getBorrower() {
		return borrower;
	}

	public void setBorrower(String borrower) {
		this.borrower = borrower;
	}

	public String getRgtn() {
		return rgtn;
	}

	public String getDeclarationDate() {
		return declarationDate;
	}

	public void setDeclarationDate(String declarationDate) {
		this.declarationDate = declarationDate;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getPurposeId() {
		return purposeId;
	}

	public void setPurposeId(String purposeId) {
		this.purposeId = purposeId;
	}

	public String getIsNRIAccount() {
		return isNRIAccount;
	}

	public void setIsNRIAccount(String isNRIAccount) {
		this.isNRIAccount = isNRIAccount;
	}

	public String getImmovableProperty() {
		return immovableProperty;
	}

	public void setImmovableProperty(String immovableProperty) {
		this.immovableProperty = immovableProperty;
	}

	public String getIsImmovablePropertyChk() {
		return isImmovablePropertyChk;
	}

	public void setIsImmovablePropertyChk(String isImmovablePropertyChk) {
		this.isImmovablePropertyChk = isImmovablePropertyChk;
	}

	public String getIsDeclarationChk() {
		return isDeclarationChk;
	}

	public void setIsDeclarationChk(String isDeclarationChk) {
		this.isDeclarationChk = isDeclarationChk;
	}

	@Override
	public String toString() {
		return "PurposeDeclarationRequestDTO [rgtn=" + rgtn + ", purposeId=" + purposeId + ", declarationDate="
				+ declarationDate + ", isNRIAccount=" + isNRIAccount + ", immovableProperty=" + immovableProperty
				+ ", isImmovablePropertyChk=" + isImmovablePropertyChk + ", isDeclarationChk=" + isDeclarationChk
				+ ", isLoanConfirm=" + isLoanConfirm + ", borrower=" + borrower + "]";
	}
	
	
}
