package com.api.oneRemit.benefit.entity;

import com.api.oneRemit.benefit.validations.Mandatory;

public class SourceFundDTO {

	@Mandatory(message = "fundSourceCode is mandatory field")
	private String fundSourceCode;
	@Mandatory(message = "fundSourceName is mandatory field")
	private String fundSourceName;
	
	public String getFundSourceCode() {
		return fundSourceCode;
	}
	public void setFundSourceCode(String fundSourceCode) {
		this.fundSourceCode = fundSourceCode;
	}
	public String getFundSourceName() {
		return fundSourceName;
	}
	public void setFundSourceName(String fundSourceName) {
		this.fundSourceName = fundSourceName;
	}
	@Override
	public String toString() {
		return "SourceFundDTO [fundSourceCode=" + fundSourceCode + ", fundSourceName=" + fundSourceName + "]";
	}
	
}
