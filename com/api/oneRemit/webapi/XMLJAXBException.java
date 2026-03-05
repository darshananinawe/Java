package com.api.oneRemit.webapi;

import java.io.IOException;

public class XMLJAXBException extends IOException {

	private static final long serialVersionUID = 1L;
	private String message;
	
	public XMLJAXBException(String message) {
		this.message = message;
	}

	public String getMessage() {
		return message;
	}
}
