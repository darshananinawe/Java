package com.api.remitGuru.webapi.entity;

public class NotificationResponseDTO extends UserDataListResponseDTO {
	
	private String newNotification;

	public String getNewNotification() {
		return newNotification;
	}

	public void setNewNotification(String newNotification) {
		this.newNotification = newNotification;
	}

	@Override
	public String toString() {
		return "NotificationResponseDTO [newNotification=" + newNotification + "]";
	}

}
