package com.api.remitGuru.webapi.entity;

public class SheduleTransactionRequestDTO extends RemitAPIRequestDTO{

	private String sendCountryCode;
	private String sendCurrencyCode;
	private String sendModeCode;
	private String programCode;
	
	private String recvCountryCode;
	private String recvCurrencyCode;
	private String recvModeCode;
	private String recvNickName;
	
	private String amount;
	private String enteredAmtCurrency;
	
	private String promoCode;
	private String paymentMode1;
	private String paymentMode2;
	private String outwardFlag;
	private String pageName;
	private String loyaltyPoints;
	
	@Override
	public String toString() {
		return "ExchangeRateRequestDTO [sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", sendModeCode=" + sendModeCode + ", programCode=" + programCode + ", recvCountryCode="
				+ recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", recvModeCode=" + recvModeCode
				+ ", recvNickName=" + recvNickName + ", amount=" + amount + ", enteredAmtCurrency=" + enteredAmtCurrency
				+ ", promoCode=" + promoCode + ", paymentMode1=" + paymentMode1 + ", paymentMode2=" + paymentMode2
				+ ", outwardFlag=" + outwardFlag + ", pageName=" + pageName + ", loyaltyPoints=" + loyaltyPoints + "]";

	}
}
