package com.api.oneRemit.benefit;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import javax.ws.rs.core.Response;

public class ResponseObject {

	private String status="OK"+Response.Status.OK.getStatusCode();
	private List<String> messages = Arrays.asList();
	private Object data =  new HashMap<Object, Object>();
	
	public Object getData() {
		return data;
	}


	public void setData(Object data) {
		this.data = data;
	}


	public String getStatus() {
		return status;
	}


	public void setStatus(String status) {
		this.status = status;
	}

	public List<String> getMessages() {
		return messages;
	}


	public void setMessages(List<String> messages) {
		this.messages = messages;
	}

	@Override
	public String toString() {
		return "ResponseObject [status=" + status + ", messages=" + messages + ", data=" + data + "]";
	}

	public ResponseObject() {
	}
}
