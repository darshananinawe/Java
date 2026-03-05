package com.api.remitGuru.webapi.entity;

public class SendProgramFeeRequestDTO extends RemitAPIRequestDTO {
	
	private String amount;
	private String programCode;
	private String sendModeCode;
	private String sendAccId;
	private String achAccId;
	
	public String getSendModeCode() {
		return sendModeCode;
	}
	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}
	public String getAmount() {
		return amount;
	}
	public void setAmount(String amount) {
		this.amount = amount;
	}
	public String getProgramCode() {
		return programCode;
	}
	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}
	public String getSendAccId() {
		return sendAccId;
	}
	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}
	public String getAchAccId() {
		return achAccId;
	}
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	
	@Override
	public String toString() {
		return "SendProgramFeeRequestDTO [amount=" + amount + ", programCode=" + programCode + ", sendModeCode="
				+ sendModeCode + ", sendAccId=" + sendAccId + ", achAccId=" + achAccId + "]";
	}

	
}
