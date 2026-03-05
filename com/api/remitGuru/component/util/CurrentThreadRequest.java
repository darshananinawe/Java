package com.api.remitGuru.component.util;

import java.util.function.Consumer;

public class CurrentThreadRequest {
	
	private static final ThreadLocal<RequestThreadAttributes> request = new ThreadLocal<>();
	

	public static void set(Consumer<RequestThreadAttributes> consumer) {
		RequestThreadAttributes requestAttributes = request.get();
		
		if(requestAttributes == null) requestAttributes =  new RequestThreadAttributes();
		
		consumer.accept(requestAttributes);
		request.set(requestAttributes);
	}
	
	public static RequestThreadAttributes get() {
		RequestThreadAttributes requestAttributes = request.get();
		if(requestAttributes == null) return new RequestThreadAttributes();
		return requestAttributes;
	}
	
	public static void clearThreadContext() {
		request.set(new RequestThreadAttributes());
	}

}
