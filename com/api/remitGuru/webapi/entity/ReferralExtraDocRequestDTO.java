package com.api.remitGuru.webapi.entity;

public class ReferralExtraDocRequestDTO extends RemitAPIRequestDTO {
	
	private String userId;
	private String TaskId;
	private String rgtn;
	private String LoginId;
	private String fileName;
	private String Comment;
	private String isMigCustomer;
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	
	public String getTaskId() {
		return TaskId;
	}
	public void setTaskId(String taskId) {
		this.TaskId = taskId;
	}
	
	public String getRgtn() {
		return rgtn;
	}
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	
	public String getLoginId() {
		return LoginId;
	}
	public void setLoginId(String loginId) {
		this.LoginId = loginId;
	}
	
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String FileName) {
		this.fileName = FileName;
	}
	
	public String getComment() {
		return Comment;
	}
	public void setComment(String comment) {
		this.Comment = comment;
	}
	public String getIsMigCustomer() {
		return isMigCustomer;
	}
	public void setIsMigCustomer(String isMigCustomer) {
		this.isMigCustomer = isMigCustomer;
	}
	@Override
	public String toString() {
		return "LRSTransactionRequestDTO [userId=" + userId + ", TaskId=" + TaskId + ","
				+ ", rgtn=" + rgtn + ", LoginId="+ LoginId +", fileName="+ fileName +", Comment="+ Comment +", isMigCustomer="+ isMigCustomer +" ]";
	}
}
