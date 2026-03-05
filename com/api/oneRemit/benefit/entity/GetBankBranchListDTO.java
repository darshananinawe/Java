package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class GetBankBranchListDTO {
	
//	@Mandatory(message = "recvCountry is mandatory field")
	BranchReceiverCountryDTO recvCountry;
	

	@Mandatory(message = "isPartnerBank is mandatory field")
	String isPartnerBank;
	
	//@Mandatory(message = "searchParam is mandatory field")
    String searchParam;
	//@Mandatory(message = "corrBankCode is mandatory field")
	String corrBankCode;
	
	@Mandatory(message = "partnerBankCode is mandatory field")
    String partnerBankCode;
	//@Mandatory(message = "disbursementMode is mandatory field")
	String disbursementMode;
	
	
	public String getIsPartnerBank() {
		return isPartnerBank;
	}
	public void setIsPartnerBank(String isPartnerBank) {
		this.isPartnerBank = isPartnerBank;
	}
	public String getSearchParam() {
		return searchParam;
	}
	public void setSearchParam(String searchParam) {
		this.searchParam = searchParam;
	}
	public String getCorrBankCode() {
		return corrBankCode;
	}
	public void setCorrBankCode(String corrBankCode) {
		this.corrBankCode = corrBankCode;
	}
	public String getPartnerBankCode() {
		return partnerBankCode;
	}
	public void setPartnerBankCode(String partnerBankCode) {
		this.partnerBankCode = partnerBankCode;
	}
	public String getDisbursementMode() {
		return disbursementMode;
	}
	public void setDisbursementMode(String disbursementMode) {
		this.disbursementMode = disbursementMode;
	}
	public BranchReceiverCountryDTO getRecvCountry() {
		return recvCountry;
	}
	public void setRecvCountry(BranchReceiverCountryDTO recvCountry) {
		this.recvCountry = recvCountry;
	}
	@Override
	public String toString() {
		return "GetBankBranchListDTO [recvCountry=" + recvCountry + ", isPartnerBank=" + isPartnerBank
				+ ", searchParam=" + searchParam + ", corrBankCode=" + corrBankCode + ", partnerBankCode="
				+ partnerBankCode + ", disbursementMode=" + disbursementMode + "]";
	}

}
