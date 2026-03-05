package com.api.remitGuru.webapi.entity;

public class SenderKYCDataResponseDTO  extends RemitAPIResponseDTO {
	
	private String jumioStatus;
	private String jumioReferenceId;
	private String isIfrKycDone;
	private String isWiseKycDone;
	private String isViaKycDone;
	private String isJumioDone;
	private String isMigratedKycDone;
	private String isMobileVerified;
	private String isEmailVerified;
	private String passportExpiryDt;
	private String isCompDtlsAdded;
	private String isDirDtlsAdded;
	private String isFirstTimeUser;
	private String dataMatchedStatus;

	private String nationalId;
	private String medicareCardNo;
	private String isMedicareCardNoAvail;
	private String kycCount;
	
	public String getJumioStatus() {
		return jumioStatus;
	}
	public void setJumioStatus(String jumioStatus) {
		this.jumioStatus = jumioStatus;
	}
	public String getJumioReferenceId() {
		return jumioReferenceId;
	}
	public void setJumioReferenceId(String jumioReferenceId) {
		this.jumioReferenceId = jumioReferenceId;
	}
	public String getIsIfrKycDone() {
		return isIfrKycDone;
	}
	public void setIsIfrKycDone(String isIfrKycDone) {
		this.isIfrKycDone = isIfrKycDone;
	}
	public String getIsWiseKycDone() {
		return isWiseKycDone;
	}
	public void setIsWiseKycDone(String isWiseKycDone) {
		this.isWiseKycDone = isWiseKycDone;
	}
	public String getIsViaKycDone() {
		return isViaKycDone;
	}
	public void setIsViaKycDone(String isViaKycDone) {
		this.isViaKycDone = isViaKycDone;
	}
	public String getIsJumioDone() {
		return isJumioDone;
	}
	public void setIsJumioDone(String isJumioDone) {
		this.isJumioDone = isJumioDone;
	}
	public String getIsMigratedKycDone() {
		return isMigratedKycDone;
	}
	public void setIsMigratedKycDone(String isMigratedKycDone) {
		this.isMigratedKycDone = isMigratedKycDone;
	}
	public String getIsMobileVerified() {
		return isMobileVerified;
	}
	public void setIsMobileVerified(String isMobileVerified) {
		this.isMobileVerified = isMobileVerified;
	}
	public String getIsEmailVerified() {
		return isEmailVerified;
	}
	public void setIsEmailVerified(String isEmailVerified) {
		this.isEmailVerified = isEmailVerified;
	}
	public String getPassportExpiryDt() {
		return passportExpiryDt;
	}
	public void setPassportExpiryDt(String passportExpiryDt) {
		this.passportExpiryDt = passportExpiryDt;
	}
	public String getIsCompDtlsAdded() {
		return isCompDtlsAdded;
	}
	public void setIsCompDtlsAdded(String isCompDtlsAdded) {
		this.isCompDtlsAdded = isCompDtlsAdded;
	}
	public String getIsDirDtlsAdded() {
		return isDirDtlsAdded;
	}
	public void setIsDirDtlsAdded(String isDirDtlsAdded) {
		this.isDirDtlsAdded = isDirDtlsAdded;
	}
	public String getIsFirstTimeUser() {
		return isFirstTimeUser;
	}
	public void setIsFirstTimeUser(String isFirstTimeUser) {
		this.isFirstTimeUser = isFirstTimeUser;
	}
	
	public String getDataMatchedStatus() {
		return dataMatchedStatus;
	}
	public void setDataMatchedStatus(String dataMatchedStatus) {
		this.dataMatchedStatus = dataMatchedStatus;
	}
	
	public String getNationalId() {
		return nationalId;
	}
	public void setNationalId(String nationalId) {
		this.nationalId = nationalId;
	}
	public String getMedicareCardNo() {
		return medicareCardNo;
	}
	public void setMedicareCardNo(String medicareCardNo) {
		this.medicareCardNo = medicareCardNo;
	}
	public String getIsMedicareCardNoAvail() {
		return isMedicareCardNoAvail;
	}
	public void setIsMedicareCardNoAvail(String isMedicareCardNoAvail) {
		this.isMedicareCardNoAvail = isMedicareCardNoAvail;
	}
	
	public String getKycCount() {
		return kycCount;
	}
	public void setKycCount(String kycCount) {
		this.kycCount = kycCount;
	}
	@Override
	public String toString() {
		return "SenderKYCDataResponseDTO [jumioStatus=" + jumioStatus + ", jumioReferenceId=" + jumioReferenceId
				+ ", isIfrKycDone=" + isIfrKycDone + ", isWiseKycDone=" + isWiseKycDone + ", isViaKycDone="
				+ isViaKycDone + ", isJumioDone=" + isJumioDone + ", isMigratedKycDone=" + isMigratedKycDone
				+ ", isMobileVerified=" + isMobileVerified + ", isEmailVerified=" + isEmailVerified
				+ ", passportExpiryDt=" + passportExpiryDt + ", isCompDtlsAdded=" + isCompDtlsAdded
				+ ", isDirDtlsAdded=" + isDirDtlsAdded + ", isFirstTimeUser=" + isFirstTimeUser + ", nationalId=" + nationalId + ", medicareCardNo=" + medicareCardNo + ", isMedicareCardNoAvail=" + isMedicareCardNoAvail + ", kycCount=" + kycCount + "]";
	}

}
