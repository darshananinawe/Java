package com.api.remitGuru.webapi.entity;

public class AUBankSSODetailsResponseDTO extends RemitAPIResponseDTO{
	private String CrnNo;
	private String AadhaarNumber;
	private String FirstName;
	private String MiddleName;
	private String LastName;
	private String Mobile;
	private String Emailid;
	private String PanNumber;
	private String Gender;
	private String Dob;
	private String ResAddress1;
	private String ResCity;
	private String ResState;
	private String ResPostCode;
	private String Nationality;
	private String Future1;
	private String Future2;
	private String NoOfAcc;
	private String AccList;
	private String BalList;
	private String RegType;
	private String SSOLoginRequest;
	private String SSOLoginResponse;
	private String CreatedDate;
	private String UserId;
	private String LoginId;
	private String SSORegResponse;
	private String isSpecifiedCustomer;
	private String flgInoperativePan;
	private String loginDevice;
	private String custIpAddress;
	
	public String getCrnNo() {
		return CrnNo;
	}

	public void setCrnNo(String crnNo) {
		CrnNo = crnNo;
	}
	
	public String getAadhaarNumber() {
		return AadhaarNumber;
	}

	public void setAadhaarNumber(String aadhaarNumber) {
		AadhaarNumber = aadhaarNumber;
	}
	
	public String getFirstName() {
		return FirstName;
	}

	public void setFirstName(String firstName) {
		FirstName = firstName;
	}
	
	public String getMiddleName() {
		return MiddleName;
	}

	public void setMiddleName(String middleName) {
		MiddleName = middleName;
	}
	
	public String getLastName() {
		return LastName;
	}

	public void setLastName(String lastName) {
		LastName = lastName;
	}
	
	public String getMobile() {
		return Mobile;
	}

	public void setMobile(String mobile) {
		Mobile = mobile;
	}
	
	public String getEmailid() {
		return Emailid;
	}

	public void setEmailid(String emailid) {
		Emailid = emailid;
	}
	
	public String getPanNumber() {
		return PanNumber;
	}

	public void setPanNumber(String panNumber) {
		PanNumber = panNumber;
	}
	
	public String getGender() {
		return Gender;
	}

	public void setGender(String gender) {
		Gender = gender;
	}
	
	public String getDob() {
		return Dob;
	}

	public void setDob(String dob) {
		Dob = dob;
	}
	
	public String getResAddress1() {
		return ResAddress1;
	}

	public void setResAddress1(String resAddress1) {
		ResAddress1 = resAddress1;
	}
	
	public String getResCity() {
		return ResCity;
	}

	public void setResCity(String resCity) {
		ResCity = resCity;
	}
	
	public String getResState() {
		return ResState;
	}

	public void setResState(String resState) {
		ResState = resState;
	}
	
	public String getResPostCode() {
		return ResPostCode;
	}

	public void setResPostCode(String resPostCode) {
		ResPostCode = resPostCode;
	}
	
	public String getNationality() {
		return Nationality;
	}

	public void setNationality(String nationality) {
		Nationality = nationality;
	}
	
	public String getFuture1() {
		return Future1;
	}

	public void setFuture1(String future1) {
		Future1 = future1;
	}
	
	public String getFuture2() {
		return Future2;
	}

	public void setFuture2(String future2) {
		Future2 = future2;
	}
	
	public String getNoOfAcc() {
		return NoOfAcc;
	}

	public void setNoOfAcc(String noOfAcc) {
		NoOfAcc = noOfAcc;
	}
	
	public String getAccList() {
		return AccList;
	}

	public void setAccList(String accList) {
		AccList = accList;
	}
	
	public String getBalList() {
		return BalList;
	}

	public void setBalList(String balList) {
		BalList = balList;
	}
	
	public String getRegType() {
		return RegType;
	}

	public void setRegType(String regType) {
		RegType = regType;
	}
	
	public String getSSOLoginRequest() {
		return SSOLoginRequest;
	}

	public void setSSOLoginRequest(String ssoLoginRequest) {
		SSOLoginRequest = ssoLoginRequest;
	}
	
	public String getSSOLoginResponse() {
		return SSOLoginResponse;
	}

	public void setSSOLoginResponse(String ssoLoginResponse) {
		SSOLoginResponse = ssoLoginResponse;
	}
	
	public String getCreatedDate() {
		return CreatedDate;
	}

	public void setCreatedDate(String createdDate) {
		CreatedDate = createdDate;
	}
	
	public String getUserId() {
		return UserId;
	}

	public void setUserId(String userId) {
		UserId = userId;
	}
	
	public String getLoginId() {
		return LoginId;
	}

	public void setLoginId(String loginId) {
		this.LoginId = loginId;
	}
	
	public String getSSORegResponse() {
		return SSORegResponse;
	}

	public void setSSORegResponse(String ssoRegResponse) {
		this.SSORegResponse = ssoRegResponse;
	}
	
	public String getIsSpecifiedCustomer() {
		return isSpecifiedCustomer;
	}

	public void setIsSpecifiedCustomer(String isSpecifiedCustomer) {
		this.isSpecifiedCustomer = isSpecifiedCustomer;
	}

	public String getFlgInoperativePan() {
		return flgInoperativePan;
	}

	public void setFlgInoperativePan(String flgInoperativePan) {
		this.flgInoperativePan = flgInoperativePan;
	}

	public String getLoginDevice() {
		return loginDevice;
	}

	public void setLoginDevice(String loginDevice) {
		this.loginDevice = loginDevice;
	}

	public String getCustIpAddress() {
		return custIpAddress;
	}

	public void setCustIpAddress(String custIpAddress) {
		this.custIpAddress = custIpAddress;
	}

	@Override
	public String toString() {
		return "AUBankIntegrationRequestDTO [CrnNo=" + CrnNo + ", AadhaarNumber=" + AadhaarNumber + ", "
				+ "FirstName=" + FirstName + ", MiddleName=" + MiddleName + ", LastName=" + LastName + ", "
				+ "Mobile=" + Mobile + ", Emailid=" + Emailid + ", PanNumber=" + PanNumber + ", "
				+ "Gender=" + Gender + ", Dob=" + Dob + ", ResAddress1=" + ResAddress1 + ", "
				+ "ResCity=" + ResCity + ", ResState="+ ResState +", ResPostCode=" + ResPostCode + ", Nationality=" + Nationality 
				+ ", Future1=" + Future1 +", Future2=" + Future2 +", NoOfAcc=" + NoOfAcc 
				+ ", AccList=" + AccList +", BalList=" + BalList +", RegType=" + RegType +", Nationality=" + Nationality 
				+ ", SSOLoginRequest=" + SSOLoginRequest +", SSOLoginResponse=" + SSOLoginResponse +", "
				+ ", CreatedDate=" + CreatedDate +", UserId=" + UserId +", LoginId=" + LoginId +", SSORegResponse=" + SSORegResponse + ", isSpecifiedCustomer=" + isSpecifiedCustomer + ", flgInoperativePan=" + flgInoperativePan + ", loginDevice=" + loginDevice + ", custIpAddress=" + custIpAddress + "]";
	}
}
