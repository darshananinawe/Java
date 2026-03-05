package com.api.remitGuru.webapi.entity;

public class RepresentativeUserReq extends RemitAPIRequestDTO{
	private String source;

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	@Override
	public String toString() {
		return "RepresentativeUserReq [source=" + source + "]";
	}
	
	
	

}
