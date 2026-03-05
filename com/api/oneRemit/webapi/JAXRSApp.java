package com.api.oneRemit.webapi;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

import com.api.oneRemit.webapi.controller.CallbackAPIController;
import com.api.oneRemit.webapi.controller.TransactionAPIController;
import com.api.remitGuru.webapi.validation.constraints.ValidationsExceptionMapper;

@ApplicationPath("/xmlservices")
public class JAXRSApp extends Application {

	@Override
	public Set<Object> getSingletons() {
		Set<Object> singletons = new HashSet<Object>();
		singletons.add(new GlobalExceptionMapper());
		singletons.add(new XMLMessageBodyReaderWriter());
		singletons.add(new XMLJAXBExceptionMapper());
		
		singletons.add(new TransactionAPIController());
		singletons.add(new CallbackAPIController());
		return singletons;
	}

	@Override
	public Set<Class<?>> getClasses() {

		//CDI Managed beans
		Set<Class<?>> s = new HashSet<>();
		s.add(ValidationsExceptionMapper.class);
		return s;
	}
 
}
