package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.controller.TabapayIntegrationHandler;
import com.api.remitGuru.component.domain.TabapayIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;


public class TabapayIntegrationHandlerBean  implements TabapayIntegrationHandler{

	TabapayIntegration mgInt = new TabapayIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getApiPropDetails(groupId, apiName);
	}
	
	public int insertTabapayQueryCard(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertTabapayQueryCard(exRateData);
	}
	
	public int updateTabapayQueryCard(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateTabapayQueryCard(exRateData);
	}

	public int insertTabapayCreateAccountCard(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertTabapayCreateAccountCard(exRateData);
	}
	
	public int updateTabapayCreateAccountCard(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateTabapayCreateAccountCard(exRateData);
	}
	
	public int insertTabapaySecureInitialize(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertTabapaySecureInitialize(exRateData);
	}
	
	public int updateTabapaySecureInitialize(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateTabapaySecureInitialize(exRateData);
	}
	
	public int insertTabapaySecureLookup(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertTabapaySecureLookup(exRateData);
	}
	
	public int updateTabapaySecureLookup(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateTabapaySecureLookup(exRateData);
	}
	
	public int insertTabapaySecureAuthenticate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertTabapaySecureAuthenticate(exRateData);
	}
	
	public int updateTabapaySecureAuthenticate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateTabapaySecureAuthenticate(exRateData);
	}

}
