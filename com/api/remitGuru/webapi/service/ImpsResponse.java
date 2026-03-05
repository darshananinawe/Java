package com.api.remitGuru.webapi.service;

import java.io.Serializable;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "ImpsResponse")
@XmlAccessorType(XmlAccessType.PROPERTY)
public class ImpsResponse implements Serializable {


	private static final long serialVersionUID = -5832796474270615148L;
	 
	private String ActCode;
	
	private String Response;
	private String BeneName;
	private String TranRefNo;
	private String BankRRN;
	private String ValidationSummary;
	
	@XmlElement(name = "ActCode")
	public String getActCode() {
		return ActCode;
	}

	public void setActCode(String actCode) {
		ActCode = actCode;
	}

	@XmlElement(name = "Response")
	public String getResponse() {
		return Response;
	}

	public void setResponse(String response) {
		Response = response;
	}

	@XmlElement(name = "BeneName")
	public String getBeneName() {
		return BeneName;
	}

	public void setBeneName(String beneName) {
		BeneName = beneName;
	}

	@XmlElement(name = "TranRefNo")
	public String getTranRefNo() {
		return TranRefNo;
	}

	public void setTranRefNo(String tranRefNo) {
		TranRefNo = tranRefNo;
	}

	@XmlElement(name = "BankRRN")
	public String getBankRRN() {
		return BankRRN;
	}

	public void setBankRRN(String bankRRN) {
		BankRRN = bankRRN;
	}

	@XmlElement(name = "ValidationSummary")
	public String getValidationSummary() {
		return ValidationSummary;
	}

	public void setValidationSummary(String validationSummary) {
		ValidationSummary = validationSummary;
	}
	
	@Override
	public String toString() {
		return "ImpsResponse [ActCode=" + ActCode + ", Response=" + Response + ", BeneName=" + BeneName + ", TranRefNo="
				+ TranRefNo + ", BankRRN=" + BankRRN + ", ValidationSummary=" + ValidationSummary + "]";
	}
	
	
}
