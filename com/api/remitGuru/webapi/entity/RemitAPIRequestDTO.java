package com.api.remitGuru.webapi.entity;

import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.hibernate.validator.constraints.NotEmpty;

import com.api.remitGuru.webapi.validation.constraints.IPAddress;
import com.api.remitGuru.webapi.validation.constraints.UpperCase;
import com.api.remitGuru.webapi.validation.constraints.ValidChannelId;
import com.api.remitGuru.webapi.validation.constraints.XSS;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@XSS
@JsonIgnoreProperties(ignoreUnknown = true)
public class RemitAPIRequestDTO {
	
	@NotNull
	@NotEmpty
	@Size(min =4, max=20)
	@Pattern(regexp = "[A-Za-z0-9]+", message="can not have special characters")
	private String requestId;
	
	@NotNull
	@NotEmpty
	@UpperCase
	@Size(max=30)
	@Pattern(regexp = "[A-Za-z]+", message="must be valid string")
	private String requestType;
	
	@NotNull
	@Size(max=20)
	@NotEmpty
	@UpperCase
	@ValidChannelId
	@Pattern(regexp = "[A-Za-z0-9_]+", message="must be valid string")
	private String channelId;
	
	@NotNull
	@Size(max=20)
	@NotEmpty
	@UpperCase
	@Pattern(regexp = "[A-Za-z0-9]+", message="must be valid string")
	private String clientId;
	
	@NotNull
	@NotEmpty
	@UpperCase
	@Size(max=20)
	@Pattern(regexp = "[A-Za-z0-9]+", message="must be valid string")
	private String groupId;
	
	@NotNull
	@NotEmpty	
	@Size(max=100)
	@Pattern(regexp = "[A-Za-z0-9~@#$%^&*()_\\-\\+:.]+", message="must be valid string")
	private String sessionId;
	
	@NotNull
	@NotEmpty
	@Size(max=60)
	@IPAddress
	private String ipAddress;
	
	@Size(min=10,max=10, message="is invalid")
	@Digits(integer = 10, fraction = 0, message="should be a numeric value")
	private String userId;
	
	private String remitRequestId;
	private String webName = "WEB1";
	private String dataFormat = "JSON";
	private String sendCountry;
	private String agencyId;
	private String branchId;
	
	public String getAgencyId() {
		return agencyId;
	}
	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}
	public String getBranchId() {
		return branchId;
	}
	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}
	public String getRequestId() {
		return requestId;
	}	
	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}
	public String getRequestType() {
		return requestType;
	}
	public void setRequestType(String requestType) {
		this.requestType = requestType;
	}
	public String getChannelId() {
		return channelId;
	}
	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}
	public String getClientId() {
		return clientId;
	}
	public void setClientId(String clientId) {
		this.clientId = clientId;
	}
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	public String getIpAddress() {
		return ipAddress;
	}
	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}	
	
	public String getRemitRequestId() {
		return remitRequestId;
	}
	public void setRemitRequestId(String remitRequestId) {
		this.remitRequestId = remitRequestId;
	}
	public String getWebName() {
		return webName;
	}
	public void setWebName(String webName) {
		this.webName = webName;
	}
	public String getDataFormat() {
		return dataFormat;
	}
	public void setDataFormat(String dataFormat) {
		this.dataFormat = dataFormat;
	}
	public String getSendCountry() {
		return sendCountry;
	}
	public void setSendCountry(String sendCountry) {
		this.sendCountry = sendCountry;
	}
	@Override
	public String toString() {
		return "RemitAPIRequestDTO [requestId=" + requestId + ", requestType=" + requestType + ", channelId="
				+ channelId + ", clientId=" + clientId + ", groupId=" + groupId + ", sessionId=" + sessionId
				+ ", ipAddress=" + ipAddress + ", userId=" + userId + ", remitRequestId=" + remitRequestId
				+ ", webName=" + webName + ", dataFormat=" + dataFormat + ", sendCountry=" + sendCountry 
				+ ", agencyId=" + agencyId + ", branchId=" + branchId 
				+ "]";
	}	
}
