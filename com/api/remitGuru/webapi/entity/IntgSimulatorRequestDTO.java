package com.api.remitGuru.webapi.entity;

public class IntgSimulatorRequestDTO extends RemitAPIRequestDTO {

	private String intgName;
	private String intgRequest;
	
	public String getIntgName() {
		return intgName;
	}
	public void setIntgName(String intgName) {
		this.intgName = intgName;
	}
	public String getIntgRequest() {
		return intgRequest;
	}
	public void setIntgRequest(String intgRequest) {
		this.intgRequest = intgRequest;
	}
	
	@Override
	public String toString() {
		return "IntgSimulatorRequestDTO [intgName=" + intgName + ", intgRequest=" + intgRequest + "]";
	}
	
}
