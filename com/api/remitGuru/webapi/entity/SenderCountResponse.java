package com.api.remitGuru.webapi.entity;

public class SenderCountResponse extends RemitAPIResponseDTO {

	private String pendingCount;
	private String currentCount;

	public String getPendingCount() {
		return pendingCount;
	}

	public void setPendingCount(String pendingCount) {
		this.pendingCount = pendingCount;
	}

	public String getCurrentCount() {
		return currentCount;
	}

	public void setCurrentCount(String currentCount) {
		this.currentCount = currentCount;
	}

	@Override
	public String toString() {
		return "SenderCountResponse [pendingCount=" + pendingCount + ", currentCount=" + currentCount + "]";
	}
	
}
