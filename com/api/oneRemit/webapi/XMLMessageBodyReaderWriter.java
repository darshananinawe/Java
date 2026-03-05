package com.api.oneRemit.webapi;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.MessageBodyReader;
import javax.ws.rs.ext.MessageBodyWriter;
import javax.ws.rs.ext.Provider;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

@Provider
@Consumes(MediaType.APPLICATION_XML)
@Produces(MediaType.APPLICATION_XML)
public class XMLMessageBodyReaderWriter implements MessageBodyWriter<Object>, MessageBodyReader<Object> {

	@Override
	public boolean isWriteable(Class<?> origin, Type type, Annotation[] annotations, MediaType mediaType) {
		return mediaType.isCompatible(MediaType.APPLICATION_XML_TYPE);
	}

	@Override
	public void writeTo(Object obj, Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType,
			MultivaluedMap<String, Object> headers, OutputStream entityStream) throws IOException {

		try {

			Marshaller marshaller = JAXBContext.newInstance(type).createMarshaller();
			marshaller.marshal(obj, entityStream);

		} catch (JAXBException e) {
			throw new XMLJAXBException("Internal server error");
		}

	}

	@Override
	public boolean isReadable(Class<?> origin, Type type, Annotation[] annotations, MediaType mediaType) {
		return mediaType.isCompatible(MediaType.APPLICATION_XML_TYPE);
	}

	@Override
	public Object readFrom(Class<Object> type, Type genericType, Annotation[] annotations, MediaType mediaType,
			MultivaluedMap<String, String> headers, InputStream entityStream) throws IOException {

		try {
			Unmarshaller unmarshaller = JAXBContext.newInstance(type).createUnmarshaller();
			return unmarshaller.unmarshal(entityStream);
		} catch (JAXBException e) {
			throw new XMLJAXBException("Invalid request");
		}
	}

	@Override
	public long getSize(Object arg0, Class<?> arg1, Type arg2, Annotation[] arg3, MediaType arg4) {
		// TODO Auto-generated method stub
		return 0;
	}
}
