package com.api.remitGuru.webapi.entity;

public class IncomingWhatsAppMsg {

    private String groupId;
	private String from;
	private String to;
	private String text;
	private String content_type;
	private String media_type;
	private String media_data;
	private String latitude;
	private String longitude;

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getFrom() {
		return this.from;
	}

	public void setFrom(String from) {
		this.from = from;
	}

	public String getTo() {
		return this.to;
	}

	public void setTo(String to) {
		this.to = to;
	}

	public String getText() {
		return this.text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getContent_type() {
		return this.content_type;
	}

	public void setContent_type(String content_type) {
		this.content_type = content_type;
	}

	public String getMedia_type() {
		return this.media_type;
	}

	public void setMedia_type(String media_type) {
		this.media_type = media_type;
	}

	public String getMedia_data() {
		return this.media_data;
	}

	public void setMedia_data(String media_data) {
		this.media_data = media_data;
	}

	public String getLatitude() {
		return this.latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getLongitude() {
		return this.longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}

	@Override
	public String toString() {
		return "IncomingWhatsAppMsg [groupId=" + groupId + ", from=" + from + ", to=" + to + ", text=" + text
				+ ", content_type=" + content_type + ", media_type=" + media_type + ", media_data=" + media_data
				+ ", latitude=" + latitude + ", longitude=" + longitude + "]";
	}
}
