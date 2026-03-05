package com.api.remitGuru.webapi.entity;

public class RecvIbanALNRequestDTO extends RemitAPIRequestDTO{

	private String recvCountry ;
	private String identifer  ;
	public String getRecvCountry() { 
		return recvCountry;
	}
	public void setRecvCountry(String recvCountry) {
		this.recvCountry = recvCountry;
	}
	public String getIdentifer() {
		return identifer;
	}
	public void setIdentifer(String identifer) {
		this.identifer = identifer;
	}
	@Override
	public String toString() {
		return "RecvIbanALNRequestDTO [recvCountry=" + recvCountry + ", identifer=" + identifer + "]";
	}
	
	
}
