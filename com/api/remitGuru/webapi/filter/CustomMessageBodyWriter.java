package com.api.remitGuru.webapi.filter;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.MessageBodyWriter;
import javax.ws.rs.ext.Provider;

import com.fasterxml.jackson.databind.ObjectMapper;

@Provider
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML}) //,MediaType.WILDCARD
public class CustomMessageBodyWriter implements MessageBodyWriter<Object> {

	public CustomMessageBodyWriter() {
		// Instantiation
	}

	@Override
	public boolean isWriteable(Class<?> target, Type type, Annotation[] annotations, MediaType mediaType) {
//		Always use this writer for return type application/json
		return true;
	}

	@Override
	public void writeTo(Object target, Class<?> clazz, Type type, Annotation[] annotations, MediaType mediaType,
			MultivaluedMap<String, Object> httpHeaders, OutputStream outputStream)
			throws IOException, WebApplicationException {

		ObjectMapper mapper = new ObjectMapper();
		String responseEntity = mapper.writeValueAsString(target);
		
		BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream,StandardCharsets.UTF_8));
		writer.append(responseEntity);
		writer.flush();
	}

	@Override
	public long getSize(Object arg0, Class<?> arg1, Type arg2, Annotation[] arg3, MediaType arg4) {
		// TODO Auto-generated method stub
		return 0;
	}

}
