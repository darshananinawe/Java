package com.api.remitGuru.webapi.entity;

public class EmailWithAttachmentDTO extends RemitAPIRequestDTO {

	private String attachment;
	private String eventName;
	private String fileName;

	public String getAttachment() {
		return attachment;
	}

	public void setAttachment(String attachment) {
		this.attachment = attachment;
	}

	public String getEventName() {
		return eventName;
	}

	public void setEventName(String eventName) {
		this.eventName = eventName;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	
	@Override
	public String toString() {
		return "EmailWithAttachmentDTO [attachment=" + attachment + ", eventName=" + eventName + ", fileName="
				+ fileName + "]";
	}
}
