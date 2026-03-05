package com.api.remitGuru.webapi.filter;

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

import javax.ws.rs.Consumes;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.MessageBodyReader;
import javax.ws.rs.ext.Provider;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.validation.constraints.LowerCase;
import com.api.remitGuru.webapi.validation.constraints.UpperCase;
import com.fasterxml.jackson.databind.ObjectMapper;

@Provider
@Consumes(value = { MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML }) //, MediaType.MEDIA_TYPE_WILDCARD
public class CustomMessageBodyReader implements MessageBodyReader<Object> {

	public CustomMessageBodyReader() {
		// Instantiation
	}

	@Override
	public boolean isReadable(Class<?> target, Type type, Annotation[] annotations, MediaType mediaType) {
		return true;
	}

	@Override
	public Object readFrom(Class<Object> target, Type type, Annotation[] annotations, MediaType mediaType,
			MultivaluedMap<String, String> httpHeaders, InputStream inputStream)
			throws IOException, WebApplicationException {

		ObjectMapper mapper = new ObjectMapper();

		try {
			Object entity = mapper.readValue(inputStream, target);
			inputStream.close();
			entity = transformCase(entity);
			return entity;

		} catch (Exception e) {
			Logger.log("readFrom : "+ e, "CustomMessageBodyReader.java", "CustomMessageBodyReader", e, Logger.CRITICAL);
			
			throw new RuntimeException("Error in request");
		}
	}

	private Object transformCase(Object entity) {

		if (entity == null) {
			return entity;
		}

		Collection<Field> fields = new ArrayList<Field>();
		Class<?> superClass = entity.getClass().getSuperclass();
		if (null != superClass) {
			fields.addAll(Arrays.asList(superClass.getDeclaredFields()));
		}
		fields.addAll(Arrays.asList(entity.getClass().getDeclaredFields()));

		for (Field field : fields) {
			boolean isUpperCase = field.isAnnotationPresent(UpperCase.class);
			boolean isLowerCase = field.isAnnotationPresent(LowerCase.class);
			if (isUpperCase) {
				try {
					field.setAccessible(true);
					Object upperCasedValue = field.get(entity);
					if (upperCasedValue instanceof String)
						upperCasedValue = upperCasedValue.toString().toUpperCase();

					field.set(entity, upperCasedValue);
				} catch (Exception e) {
					// NOOP
				}
			} else if (isLowerCase) {
				try {
					field.setAccessible(true);
					Object lowerCasedValue = field.get(entity);
					if (lowerCasedValue instanceof String)
						lowerCasedValue = lowerCasedValue.toString().toLowerCase();

					field.set(entity, lowerCasedValue);
				} catch (Exception e) {
					// NOOP
				}
			}
		}
		return entity;
	}

}
