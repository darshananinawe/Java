package com.api.remitGuru.webapi.entity;

public class UserDocumentRequestDTO extends RemitAPIRequestDTO {
	
	private String docfor;
	private String recvnickName;
	private String refId;
	private String orderId;
	private String isActive;
	
	
	
	 
 
	public String getOrderId() {
		return orderId;
	}
	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}
	public String getIsActive() {
		return isActive;
	}
	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}
	public String getDocfor() {
		return docfor;
	}
	public void setDocfor(String docfor) {
		this.docfor = docfor;
	}
	public String getRecvnickName() {
		return recvnickName;
	}
	public void setRecvnickName(String recvnickName) {
		this.recvnickName = recvnickName;
	}
	public String getRefId() {
		return refId;
	}
	public void setRefId(String refId) {
		this.refId = refId;
	}
	
	
}
