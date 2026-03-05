package com.api.oneRemit.webapi.entity;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

@XmlAccessorType(XmlAccessType.FIELD)
public class ErrorDetail{

	@XmlElement
	String field;
	@XmlElement
	String message;
	public ErrorDetail() {
	}
	public ErrorDetail(String field, String message) {
		this.field = field;
		this.message = message;
	}
}