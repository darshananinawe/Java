package com.api.remitGuru.webapi.entity;

import java.util.Arrays;

import javax.validation.Valid;

public class PaymentDetailsRequestDTO extends RemitAPIRequestDTO {
	
	private String rgtn;
	private String countryCode;
	private String currencyCode;
	private String amtPayable;
	private String totAmtPaid;
	private String amtReturned;
	private String payMode1;
	private String payModeAmt1;
	private String payModeRefNo1;
	private String payModeDate1;
	private String bankName1;
	private String payMode2;
	private String payModeAmt2;
	private String payModeRefNo2;
	private String payModeDate2;
	private String bankName2;
	private String payMode3;
	private String payModeAmt3;
	private String payModeRefNo3;
	private String payModeDate3;
	private String bankName3;
	private String payMode4;
	private String payModeAmt4;
	private String payModeRefNo4;
	private String payModeDate4;
	private String bankName4;
	private String payMode5;
	private String payModeAmt5;
	private String payModeRefNo5;
	private String payModeDate5;
	private String bankName5;
	private String agencyToken;
	
	@Valid  //child class validation kicks in
	DemonimationData[] denominationData;
		
	public PaymentDetailsRequestDTO(){
	}
	
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	
	
	public String getAgencyToken() {
		return agencyToken;
	}

	public void setAgencyToken(String agencyToken) {
		this.agencyToken = agencyToken;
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
	public String getAmtPayable() {
		return amtPayable;
	}
	public void setAmtPayable(String amtPayable) {
		this.amtPayable = amtPayable;
	}
	public String getTotAmtPaid() {
		return totAmtPaid;
	}
	public void setTotAmtPaid(String totAmtPaid) {
		this.totAmtPaid = totAmtPaid;
	}
	public String getAmtReturned() {
		return amtReturned;
	}
	public void setAmtReturned(String amtReturned) {
		this.amtReturned = amtReturned;
	}
	public String getPayMode1() {
		return payMode1;
	}
	public void setPayMode1(String payMode1) {
		this.payMode1 = payMode1;
	}
	public String getPayModeAmt1() {
		return payModeAmt1;
	}
	public void setPayModeAmt1(String payModeAmt1) {
		this.payModeAmt1 = payModeAmt1;
	}
	public String getPayModeRefNo1() {
		return payModeRefNo1;
	}
	public void setPayModeRefNo1(String payModeRefNo1) {
		this.payModeRefNo1 = payModeRefNo1;
	}
	public String getPayModeDate1() {
		return payModeDate1;
	}
	public void setPayModeDate1(String payModeDate1) {
		this.payModeDate1 = payModeDate1;
	}
	public String getBankName1() {
		return bankName1;
	}
	public void setBankName1(String bankName1) {
		this.bankName1 = bankName1;
	}
	public String getPayMode2() {
		return payMode2;
	}
	public void setPayMode2(String payMode2) {
		this.payMode2 = payMode2;
	}
	public String getPayModeAmt2() {
		return payModeAmt2;
	}
	public void setPayModeAmt2(String payModeAmt2) {
		this.payModeAmt2 = payModeAmt2;
	}
	public String getPayModeRefNo2() {
		return payModeRefNo2;
	}
	public void setPayModeRefNo2(String payModeRefNo2) {
		this.payModeRefNo2 = payModeRefNo2;
	}
	public String getPayModeDate2() {
		return payModeDate2;
	}
	public void setPayModeDate2(String payModeDate2) {
		this.payModeDate2 = payModeDate2;
	}
	public String getBankName2() {
		return bankName2;
	}
	public void setBankName2(String bankName2) {
		this.bankName2 = bankName2;
	}
	
	public String getPayMode3() {
		return payMode3;
	}

	public void setPayMode3(String payMode3) {
		this.payMode3 = payMode3;
	}

	public String getPayModeAmt3() {
		return payModeAmt3;
	}

	public void setPayModeAmt3(String payModeAmt3) {
		this.payModeAmt3 = payModeAmt3;
	}

	public String getPayModeRefNo3() {
		return payModeRefNo3;
	}

	public void setPayModeRefNo3(String payModeRefNo3) {
		this.payModeRefNo3 = payModeRefNo3;
	}

	public String getPayModeDate3() {
		return payModeDate3;
	}

	public void setPayModeDate3(String payModeDate3) {
		this.payModeDate3 = payModeDate3;
	}

	public String getBankName3() {
		return bankName3;
	}

	public void setBankName3(String bankName3) {
		this.bankName3 = bankName3;
	}

	public String getPayMode4() {
		return payMode4;
	}

	public void setPayMode4(String payMode4) {
		this.payMode4 = payMode4;
	}

	public String getPayModeAmt4() {
		return payModeAmt4;
	}

	public void setPayModeAmt4(String payModeAmt4) {
		this.payModeAmt4 = payModeAmt4;
	}

	public String getPayModeRefNo4() {
		return payModeRefNo4;
	}

	public void setPayModeRefNo4(String payModeRefNo4) {
		this.payModeRefNo4 = payModeRefNo4;
	}

	public String getPayModeDate4() {
		return payModeDate4;
	}

	public void setPayModeDate4(String payModeDate4) {
		this.payModeDate4 = payModeDate4;
	}

	public String getBankName4() {
		return bankName4;
	}

	public void setBankName4(String bankName4) {
		this.bankName4 = bankName4;
	}

	public String getPayMode5() {
		return payMode5;
	}

	public void setPayMode5(String payMode5) {
		this.payMode5 = payMode5;
	}

	public String getPayModeAmt5() {
		return payModeAmt5;
	}

	public void setPayModeAmt5(String payModeAmt5) {
		this.payModeAmt5 = payModeAmt5;
	}

	public String getPayModeRefNo5() {
		return payModeRefNo5;
	}

	public void setPayModeRefNo5(String payModeRefNo5) {
		this.payModeRefNo5 = payModeRefNo5;
	}

	public String getPayModeDate5() {
		return payModeDate5;
	}

	public void setPayModeDate5(String payModeDate5) {
		this.payModeDate5 = payModeDate5;
	}

	public String getBankName5() {
		return bankName5;
	}

	public void setBankName5(String bankName5) {
		this.bankName5 = bankName5;
	}

	public DemonimationData[] getDenominationData() {
		return denominationData;
	}
	public void setDenominationData(DemonimationData[] denominationData) {
		this.denominationData = denominationData;
	}

	@Override
	public String toString() {
		return "PaymentDetailsRequestDTO [rgtn=" + rgtn + ", countryCode=" + countryCode + ", currencyCode="
				+ currencyCode + ", amtPayable=" + amtPayable + ", totAmtPaid=" + totAmtPaid + ", amtReturned="
				+ amtReturned + ", payMode1=" + payMode1 + ", payModeAmt1=" + payModeAmt1 + ", payModeRefNo1="
				+ payModeRefNo1 + ", payModeDate1=" + payModeDate1 + ", bankName1=" + bankName1 + ", payMode2="
				+ payMode2 + ", payModeAmt2=" + payModeAmt2 + ", payModeRefNo2=" + payModeRefNo2 + ", payModeDate2="
				+ payModeDate2 + ", bankName2=" + bankName2 + ", payMode3=" + payMode3 + ", payModeAmt3=" + payModeAmt3
				+ ", payModeRefNo3=" + payModeRefNo3 + ", payModeDate3=" + payModeDate3 + ", bankName3=" + bankName3
				+ ", payMode4=" + payMode4 + ", payModeAmt4=" + payModeAmt4 + ", payModeRefNo4=" + payModeRefNo4
				+ ", payModeDate4=" + payModeDate4 + ", bankName4=" + bankName4 + ", payMode5=" + payMode5
				+ ", payModeAmt5=" + payModeAmt5 + ", payModeRefNo5=" + payModeRefNo5 + ", payModeDate5=" + payModeDate5
				+ ", bankName5=" + bankName5 + ", denominationData=" + Arrays.toString(denominationData) + "]";
	}

}
