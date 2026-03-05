package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.BeyonMoneyIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(BeyonMoneyIntegrationHandler.class)
public class BeyonMoneyIntegrationHandlerBean  implements BeyonMoneyIntegrationHandler{
	private  SessionContext sessionContext = null;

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
