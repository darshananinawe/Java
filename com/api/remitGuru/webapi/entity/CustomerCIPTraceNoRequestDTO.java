package com.api.remitGuru.webapi.entity;
import java.util.List;
import java.util.Map;

public class CustomerCIPTraceNoRequestDTO extends RemitAPIRequestDTO {
	
	private String traceNo;
	private String rgtn;
	private String loginId;
	private String urtUserId;
	private List<Map<String, String>> utrs;
	
	public String getTraceNo() {
		return traceNo;
	}
	public void setTraceNo(String traceNo) {
		this.traceNo = traceNo;
	}
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	
	public String getLoginId() {
		return loginId;
	}
	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}
	
	public String getUrtUserId() {
		return urtUserId;
	}
	public void setUrtUserId(String urtUserId) {
		this.urtUserId = urtUserId;
	}
	
	public List<Map<String, String>> getUtrs() {
		return utrs;
	}
	public void setUtrs(List<Map<String, String>> utrs) {
		this.utrs = utrs;
	}
	
	@Override
	public String toString() {
		return "CustomerCIPTraceNoRequestDTO [traceNo=" + traceNo + ", rgtn=" + rgtn 
		    + ", loginId=" + loginId + ", urtUserId=" + urtUserId 
		    + ", utrs=" + utrs + "]";
	}
}
	 
	
	


