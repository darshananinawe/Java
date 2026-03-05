package com.api.remitGuru.component.util;

import java.util.HashMap;
import java.util.Map;

public class RequestThreadAttributes {

	private Map<RequestAttributeTypes, String> attributes = new HashMap<>();
	
	public RequestThreadAttributes put(RequestAttributeTypes key, String value) {
		this.attributes.put(key,value);
		return this;
	}
	
	public String get(RequestAttributeTypes key) {
		
		String value = this.attributes.get(key);
		if(value == null) return "";
		return value;
	}

	@Override
	public String toString() {
		return "RequestAttributes [attributes=" + attributes + "]";
	}
	
	
}
