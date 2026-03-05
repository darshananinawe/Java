package com.api.remitGuru.webapi.entity;

public class ReceiverCountResponse extends RemitAPIResponseDTO  {
	
	private String pendingCount;
	private String currentCount;
	

	public String getCurrentCount() {
		return currentCount;
	}

	public void setCurrentCount(String currentCount) {
		this.currentCount = currentCount;
	}

	public String getPendingCount() {
		return pendingCount;
	}

	public void setPendingCount(String pendingCount) {
		this.pendingCount = pendingCount;
	}

	@Override
	public String toString() {
		return "ReceiverCountResponse [pendingCount=" + pendingCount + ", currentCount=" + currentCount + "]";
	}

}
