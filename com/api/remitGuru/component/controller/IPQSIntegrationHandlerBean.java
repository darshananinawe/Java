package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.IPQSIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(IPQSIntegrationHandler.class)
public class IPQSIntegrationHandlerBean  implements IPQSIntegrationHandler{
	private  SessionContext sessionContext = null;

	IPQSIntegration mgInt = new IPQSIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getApiPropDetails(groupId, apiName);
	}
	
	public int insertIPQSPhoneNumberValidation(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertIPQSPhoneNumberValidation(exRateData);
	}
	
	public int updateIPQSPhoneNumberValidation(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateIPQSPhoneNumberValidation(exRateData);
	}

	public int insertIPQSEmailVerification(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertIPQSEmailVerification(exRateData);
	}
	
	public int updateIPQSEmailVerification(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateIPQSEmailVerification(exRateData);
	}
	
}
