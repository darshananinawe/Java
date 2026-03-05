package com.api.remitGuru.webapi.entity;

public class LoggerRequestDTO {

	private String groupId;
	private String logText;
	private String callerFileName;
	private String logFileName;
	private String stackTrace;
	private String msgLevel;
	
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}
	public String getLogText() {
		return logText;
	}
	public void setLogText(String logText) {
		this.logText = logText;
	}
	public String getCallerFileName() {
		return callerFileName;
	}
	public void setCallerFileName(String callerFileName) {
		this.callerFileName = callerFileName;
	}
	public String getLogFileName() {
		return logFileName;
	}
	public void setLogFileName(String logFileName) {
		this.logFileName = logFileName;
	}
	public String getStackTrace() {
		return stackTrace;
	}
	public void setStackTrace(String stackTrace) {
		this.stackTrace = stackTrace;
	}
	public String getMsgLevel() {
		return msgLevel;
	}
	public void setMsgLevel(String msgLevel) {
		this.msgLevel = msgLevel;
	}
	
	@Override
	public String toString() {
		return "LoggerRequestDTO [groupId=" + groupId + ", logText=" + logText + ", callerFileName=" + callerFileName
				+ ", logFileName=" + logFileName + ", stackTrace=" + stackTrace + ", msgLevel=" + msgLevel + "]";
	}	
	
}
