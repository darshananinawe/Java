package com.api.remitGuru.webapi.entity;

public class OnboardingSSORequestDTO extends RemitAPIRequestDTO {

	private String loginId;
	private String roleId;
	private String roleName;
	private String roleType;
	private String password;
	private String sendCategoryId;
	private String customerType;
	private String salutation;
	private String firstName;
	private String middleName;
	private String lastName;
	private String motherName;
	private String fatherName;
	private String dob;
	private String gender;
	private String mobileNo;
	private String email;
	private String nationality;
	private String maritalStatus;
	private String occupation;
	private String profession;
	private String industry;
	private String designation;
	private String education;
	private String grossAnnualIncome;
	private String companyName;
	private String yearsOfExperience;

	// Consents
	private String marketingConsents;
	private String dataSharingConsents;
	private String tnc;
	private String kycStatus;
	private String additionalInfo6;
	private String additionalInfo7;
	private String additionalInfo8;
	private String additionalInfo9;
	private String additionalInfo10;
	private String forcePasswordChange;
	private String idCount;
	private String riskScore;
	private String recvCountryCode;

	private IDDocDetailsDTO idDocDetails1;
	private IDDocDetailsDTO idDocDetails2;
	// Permanent Address
	private OnboardingAddressDTO permanentAddress;
	// Communication Address
	private OnboardingAddressDTO communicationAddress;

	private String pep;

	private String kycInitiationDate;
	private String kycCompletionDate;
	private String kycLatestInitiationDate;
	private String kycLatestCompletionDate;
	private String riskRatingFlag;
	private String riskEvalutionDate;
	private String riskEvalutionLatestDate;

	public String getRecvCountryCode() {
		return recvCountryCode;
	}

	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getRoleId() {
		return roleId;
	}

	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}

	public String getSendCategoryId() {
		return sendCategoryId;
	}

	public void setSendCategoryId(String sendCategoryId) {
		this.sendCategoryId = sendCategoryId;
	}

	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public String getRoleType() {
		return roleType;
	}

	public void setRoleType(String roleType) {
		this.roleType = roleType;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public OnboardingAddressDTO getPermanentAddress() {
		return permanentAddress;
	}

	public void setPermanentAddress(OnboardingAddressDTO permanentAddress) {
		this.permanentAddress = permanentAddress;
	}

	public OnboardingAddressDTO getCommunicationAddress() {
		return communicationAddress;
	}

	public void setCommunicationAddress(OnboardingAddressDTO communicationAddress) {
		this.communicationAddress = communicationAddress;
	}

	public String getCustomerType() {
		return customerType;
	}

	public void setCustomerType(String customerType) {
		this.customerType = customerType;
	}

	public String getSalutation() {
		return salutation;
	}

	public void setSalutation(String salutation) {
		this.salutation = salutation;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getMiddleName() {
		return middleName;
	}

	public void setMiddleName(String middleName) {
		this.middleName = middleName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getMotherName() {
		return motherName;
	}

	public void setMotherName(String motherName) {
		this.motherName = motherName;
	}

	public String getFatherName() {
		return fatherName;
	}

	public void setFatherName(String fatherName) {
		this.fatherName = fatherName;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getMaritalStatus() {
		return maritalStatus;
	}

	public void setMaritalStatus(String maritalStatus) {
		this.maritalStatus = maritalStatus;
	}

	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public String getProfession() {
		return profession;
	}

	public void setProfession(String profession) {
		this.profession = profession;
	}

	public String getIndustry() {
		return industry;
	}

	public void setIndustry(String industry) {
		this.industry = industry;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getEducation() {
		return education;
	}

	public void setEducation(String education) {
		this.education = education;
	}

	public String getGrossAnnualIncome() {
		return grossAnnualIncome;
	}

	public void setGrossAnnualIncome(String grossAnnualIncome) {
		this.grossAnnualIncome = grossAnnualIncome;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getYearsOfExperience() {
		return yearsOfExperience;
	}

	public void setYearsOfExperience(String yearsOfExperience) {
		this.yearsOfExperience = yearsOfExperience;
	}

	public String getMarketingConsents() {
		return marketingConsents;
	}

	public void setMarketingConsents(String marketingConsents) {
		this.marketingConsents = marketingConsents;
	}

	public String getDataSharingConsents() {
		return dataSharingConsents;
	}

	public void setDataSharingConsents(String dataSharingConsents) {
		this.dataSharingConsents = dataSharingConsents;
	}

	public String getTnc() {
		return tnc;
	}

	public void setTnc(String tnc) {
		this.tnc = tnc;
	}

	public String getKycStatus() {
		return kycStatus;
	}

	public void setKycStatus(String kycStatus) {
		this.kycStatus = kycStatus;
	}

	public String getAdditionalInfo6() {
		return additionalInfo6;
	}

	public void setAdditionalInfo6(String additionalInfo6) {
		this.additionalInfo6 = additionalInfo6;
	}

	public String getAdditionalInfo7() {
		return additionalInfo7;
	}

	public void setAdditionalInfo7(String additionalInfo7) {
		this.additionalInfo7 = additionalInfo7;
	}

	public String getAdditionalInfo8() {
		return additionalInfo8;
	}

	public void setAdditionalInfo8(String additionalInfo8) {
		this.additionalInfo8 = additionalInfo8;
	}

	public String getAdditionalInfo9() {
		return additionalInfo9;
	}

	public void setAdditionalInfo9(String additionalInfo9) {
		this.additionalInfo9 = additionalInfo9;
	}

	public String getAdditionalInfo10() {
		return additionalInfo10;
	}

	public void setAdditionalInfo10(String additionalInfo10) {
		this.additionalInfo10 = additionalInfo10;
	}

	public String getForcePasswordChange() {
		return forcePasswordChange;
	}

	public void setForcePasswordChange(String forcePasswordChange) {
		this.forcePasswordChange = forcePasswordChange;
	}

	public String getIdCount() {
		return idCount;
	}

	public void setIdCount(String idCount) {
		this.idCount = idCount;
	}

	public String getRiskScore() {
		return riskScore;
	}

	public void setRiskScore(String riskScore) {
		this.riskScore = riskScore;
	}

	public IDDocDetailsDTO getIdDocDetails1() {
		return idDocDetails1;
	}

	public void setIdDocDetails1(IDDocDetailsDTO idDocDetails1) {
		this.idDocDetails1 = idDocDetails1;
	}

	public IDDocDetailsDTO getIdDocDetails2() {
		return idDocDetails2;
	}

	public void setIdDocDetails2(IDDocDetailsDTO idDocDetails2) {
		this.idDocDetails2 = idDocDetails2;
	}

	public String getPep() {
		return pep;
	}

	public void setPep(String pep) {
		this.pep = pep;
	}

	public String getKycInitiationDate() {
		return kycInitiationDate;
	}

	public void setKycInitiationDate(String kycInitiationDate) {
		this.kycInitiationDate = kycInitiationDate;
	}

	public String getKycCompletionDate() {
		return kycCompletionDate;
	}

	public void setKycCompletionDate(String kycCompletionDate) {
		this.kycCompletionDate = kycCompletionDate;
	}

	public String getKycLatestInitiationDate() {
		return kycLatestInitiationDate;
	}

	public void setKycLatestInitiationDate(String kycLatestInitiationDate) {
		this.kycLatestInitiationDate = kycLatestInitiationDate;
	}

	public String getKycLatestCompletionDate() {
		return kycLatestCompletionDate;
	}

	public void setKycLatestCompletionDate(String kycLatestCompletionDate) {
		this.kycLatestCompletionDate = kycLatestCompletionDate;
	}

	public String getRiskRatingFlag() {
		return riskRatingFlag;
	}

	public void setRiskRatingFlag(String riskRatingFlag) {
		this.riskRatingFlag = riskRatingFlag;
	}

	public String getRiskEvalutionDate() {
		return riskEvalutionDate;
	}

	public void setRiskEvalutionDate(String riskEvalutionDate) {
		this.riskEvalutionDate = riskEvalutionDate;
	}

	public String getRiskEvalutionLatestDate() {
		return riskEvalutionLatestDate;
	}

	public void setRiskEvalutionLatestDate(String riskEvalutionLatestDate) {
		this.riskEvalutionLatestDate = riskEvalutionLatestDate;
	}

	@Override
	public String toString() {
		return "OnboardingSSORequestDTO [loginId=" + loginId + ", roleId=" + roleId + ", roleName=" + roleName
				+ ", roleType=" + roleType + ", password=" + password + ", sendCategoryId=" + sendCategoryId
				+ ", customerType=" + customerType + ", salutation=" + salutation + ", firstName=" + firstName
				+ ", middleName=" + middleName + ", lastName=" + lastName + ", motherName=" + motherName
				+ ", fatherName=" + fatherName + ", dob=" + dob + ", gender=" + gender + ", mobileNo=" + mobileNo
				+ ", email=" + email + ", nationality=" + nationality + ", maritalStatus=" + maritalStatus
				+ ", occupation=" + occupation + ", profession=" + profession + ", industry=" + industry
				+ ", designation=" + designation + ", education=" + education + ", grossAnnualIncome="
				+ grossAnnualIncome + ", companyName=" + companyName + ", yearsOfExperience=" + yearsOfExperience
				+ ", marketingConsents=" + marketingConsents + ", dataSharingConsents=" + dataSharingConsents + ", tnc="
				+ tnc + ", kycStatus=" + kycStatus + ", additionalInfo6=" + additionalInfo6 + ", additionalInfo7="
				+ additionalInfo7 + ", additionalInfo8=" + additionalInfo8 + ", additionalInfo9=" + additionalInfo9
				+ ", additionalInfo10=" + additionalInfo10 + ", forcePasswordChange=" + forcePasswordChange
				+ ", idCount=" + idCount + ", riskScore=" + riskScore + ", recvCountryCode=" + recvCountryCode
				+ ", idDocDetails1=" + idDocDetails1 + ", idDocDetails2=" + idDocDetails2 + ", permanentAddress="
				+ permanentAddress + ", communicationAddress=" + communicationAddress + ", pep=" + pep
				+ ", kycInitiationDate=" + kycInitiationDate + ", kycCompletionDate=" + kycCompletionDate
				+ ", kycLatestInitiationDate=" + kycLatestInitiationDate + ", kycLatestCompletionDate="
				+ kycLatestCompletionDate + ", riskRatingFlag=" + riskRatingFlag + ", riskEvalutionDate="
				+ riskEvalutionDate + ", riskEvalutionLatestDate=" + riskEvalutionLatestDate + "]";
	}

}