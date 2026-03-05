package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.controller.BeyonMoneyIntegrationHandler;
import com.api.remitGuru.component.domain.BeyonMoneyIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class BeyonMoneyIntegrationHandlerBean  implements BeyonMoneyIntegrationHandler{
	
	BeyonMoneyIntegration mgInt = new BeyonMoneyIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.getApiPropDetails(groupId, apiName);
	}

	public int insertBeyonMoneyUpdateSender(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertBeyonMoneyUpdateSender(exRateData);
	}
	
	public int updateBeyonMoneyUpdateSender(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateBeyonMoneyUpdateSender(exRateData);
	}
	
	public int insertBeyonMoneyAuthToken(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.insertBeyonMoneyAuthToken(exRateData);
	}
	
	public int updateBeyonMoneyAuthToken(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return mgInt.updateBeyonMoneyAuthToken(exRateData);
	}
	
}
