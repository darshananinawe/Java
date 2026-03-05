package com.api.remitGuru.webapi.entity;

public class UserRiskProfileResponseDTO extends RemitAPIResponseDTO {

	private String tncFlag;
	private String dobFlag;
	private String genderFlag;	
	private String commAddressFlag;
	
	private String mobileNoFlag;
	private String addressFlag;	
	
	private String nextAction;
	
	private String branchKyc;	

	private String jumioStatus;
	
	private String transUnionStatus;	
	private String transUnionReason;
	
	private String shuftiProStatus;
	
	private String fircoTrustStatus;
	
	private String experianStatus;
	private String experianReason;
	
	private String branchKYCApplicable;
	private String canadaPostApplicable;
	private String canadaPostKYCFlag;
	
	private String registrationFlag;
	private String isMobileUpdate;
	private String docUploadRequired;
	private String verificationRequired;
	private String passportRequired;
	private String passportExpired;	
	private String nextActionMessage;
	
	private String kycStatus;	
	private String isDocUploaded;	
	private String kycReviewStatus;	
	private String docKycStatus;	
	private String userMasterLoginID;	
	
	public String getFircoTrustStatus() {
		return fircoTrustStatus;
	}

	public void setFircoTrustStatus(String fircoTrustStatus) {
		this.fircoTrustStatus = fircoTrustStatus;
	}

	public String getUserMasterLoginID() {
		return userMasterLoginID;
	}

	public void setUserMasterLoginID(String userMasterLoginID) {
		this.userMasterLoginID = userMasterLoginID;
	}

	public String getKycReviewStatus() {
		return kycReviewStatus;
	}

	public void setKycReviewStatus(String kycReviewStatus) {
		this.kycReviewStatus = kycReviewStatus;
	}

	public String getDocKycStatus() {
		return docKycStatus;
	}

	public void setDocKycStatus(String docKycStatus) {
		this.docKycStatus = docKycStatus;
	}

	public String getIsDocUploaded() {
		return isDocUploaded;
	}

	public void setIsDocUploaded(String isDocUploaded) {
		this.isDocUploaded = isDocUploaded;
	}

	public String getKycStatus() {
		return kycStatus;
	}

	public void setKycStatus(String kycStatus) {
		this.kycStatus = kycStatus;
	}

	public String getNextActionMessage() {
		return nextActionMessage;
	}

	public void setNextActionMessage(String nextActionMessage) {
		this.nextActionMessage = nextActionMessage;
	}

	public String getCanadaPostKYCFlag() {
		return canadaPostKYCFlag;
	}

	public void setCanadaPostKYCFlag(String canadaPostKYCFlag) {
		this.canadaPostKYCFlag = canadaPostKYCFlag;
	}

	public String getBranchKYCApplicable() {
		return branchKYCApplicable;
	}

	public void setBranchKYCApplicable(String branchKYCApplicable) {
		this.branchKYCApplicable = branchKYCApplicable;
	}

	public String getCanadaPostApplicable() {
		return canadaPostApplicable;
	}

	public void setCanadaPostApplicable(String canadaPostApplicable) {
		this.canadaPostApplicable = canadaPostApplicable;
	}

	public String getBranchKyc() {
		return branchKyc;
	}

	public void setBranchKyc(String branchKyc) {
		this.branchKyc = branchKyc;
	}
	
	public String getGenderFlag() {
		return genderFlag;
	}

	public void setGenderFlag(String genderFlag) {
		this.genderFlag = genderFlag;
	}
	
	public String getTncFlag() {
		return tncFlag;
	}

	public void setTncFlag(String tncFlag) {
		this.tncFlag = tncFlag;
	}

	public String getDobFlag() {
		return dobFlag;
	}

	public void setDobFlag(String dobFlag) {
		this.dobFlag = dobFlag;
	}

	public String getMobileNoFlag() {
		return mobileNoFlag;
	}

	public void setMobileNoFlag(String mobileNoFlag) {
		this.mobileNoFlag = mobileNoFlag;
	}

	public String getAddressFlag() {
		return addressFlag;
	}

	public void setAddressFlag(String addressFlag) {
		this.addressFlag = addressFlag;
	}

	public String getRegistrationFlag() {
		return registrationFlag;
	}

	public void setRegistrationFlag(String registrationFlag) {
		this.registrationFlag = registrationFlag;
	}

	public String getIsMobileUpdate() {
		return isMobileUpdate;
	}

	public void setIsMobileUpdate(String isMobileUpdate) {
		this.isMobileUpdate = isMobileUpdate;
	}

	public String getDocUploadRequired() {
		return docUploadRequired;
	}

	public void setDocUploadRequired(String docUploadRequired) {
		this.docUploadRequired = docUploadRequired;
	}

	public String getVerificationRequired() {
		return verificationRequired;
	}

	public void setVerificationRequired(String verificationRequired) {
		this.verificationRequired = verificationRequired;
	}

	public String getPassportRequired() {
		return passportRequired;
	}

	public void setPassportRequired(String passportRequired) {
		this.passportRequired = passportRequired;
	}

	public String getPassportExpired() {
		return passportExpired;
	}

	public void setPassportExpired(String passportExpired) {
		this.passportExpired = passportExpired;
	}

	public String getJumioStatus() {
		return jumioStatus;
	}

	public void setJumioStatus(String jumioStatus) {
		this.jumioStatus = jumioStatus;
	}

	public String getTransUnionStatus() {
		return transUnionStatus;
	}

	public void setTransUnionStatus(String transUnionStatus) {
		this.transUnionStatus = transUnionStatus;
	}

	public String getTransUnionReason() {
		return transUnionReason;
	}

	public void setTransUnionReason(String transUnionReason) {
		this.transUnionReason = transUnionReason;
	}

	public String getExperianStatus() {
		return experianStatus;
	}

	public void setExperianStatus(String experianStatus) {
		this.experianStatus = experianStatus;
	}

	public String getExperianReason() {
		return experianReason;
	}

	public void setExperianReason(String experianReason) {
		this.experianReason = experianReason;
	}

	public String getShuftiProStatus() {
		return shuftiProStatus;
	}

	public void setShuftiProStatus(String shuftiProStatus) {
		this.shuftiProStatus = shuftiProStatus;
	}

	public String getNextAction() {
		return nextAction;
	}

	public void setNextAction(String nextAction) {
		this.nextAction = nextAction;
	}
	
	public String getCommAddressFlag() {
		return commAddressFlag;
	}

	public void setCommAddressFlag(String commAddressFlag) {
		this.commAddressFlag = commAddressFlag;
	}

	@Override
	public String toString() {
		return "UserRiskProfileResponseDTO [tncFlag=" + tncFlag + ", dobFlag=" + dobFlag + ", genderFlag=" + genderFlag
				+ ", commAddressFlag=" + commAddressFlag + ", mobileNoFlag=" + mobileNoFlag + ", addressFlag="
				+ addressFlag + ", nextAction=" + nextAction + ", branchKyc=" + branchKyc + ", jumioStatus="
				+ jumioStatus + ", transUnionStatus=" + transUnionStatus + ", transUnionReason=" + transUnionReason
				+ ", shuftiProStatus=" + shuftiProStatus + ", fircoTrustStatus=" + fircoTrustStatus
				+ ", experianStatus=" + experianStatus + ", experianReason=" + experianReason + ", branchKYCApplicable="
				+ branchKYCApplicable + ", canadaPostApplicable=" + canadaPostApplicable + ", canadaPostKYCFlag="
				+ canadaPostKYCFlag + ", registrationFlag=" + registrationFlag + ", isMobileUpdate=" + isMobileUpdate
				+ ", docUploadRequired=" + docUploadRequired + ", verificationRequired=" + verificationRequired
				+ ", passportRequired=" + passportRequired + ", passportExpired=" + passportExpired
				+ ", nextActionMessage=" + nextActionMessage + ", kycStatus=" + kycStatus + ", isDocUploaded="
				+ isDocUploaded + ", kycReviewStatus=" + kycReviewStatus + ", docKycStatus=" + docKycStatus
				+ ", userMasterLoginID=" + userMasterLoginID + "]";
	}
}
