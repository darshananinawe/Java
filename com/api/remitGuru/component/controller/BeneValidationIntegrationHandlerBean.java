package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import com.api.remitGuru.component.domain.BeneValidationIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;
import javax.ejb.Stateless;

@Stateless
@Remote(BeneValidationIntegrationHandler.class)
public class BeneValidationIntegrationHandlerBean  implements BeneValidationIntegrationHandler{
	private  SessionContext sessionContext = null;

	BeneValidationIntegration beneValidationIntegration = new BeneValidationIntegration();
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return beneValidationIntegration.getApiPropDetails(groupId, apiName);
	}

	public int insertNameMatchWithPercentage(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return beneValidationIntegration.insertNameMatchWithPercentage(exRateData);
	}
	
	public int updateNameMatchWithPercentage(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return beneValidationIntegration.updateNameMatchWithPercentage(exRateData);
	}
	
	public int insertIMPSNameEquiry(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return beneValidationIntegration.insertIMPSNameEquiry(exRateData);
	}
	
	public int updateIMPSNameEquiry(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return beneValidationIntegration.updateIMPSNameEquiry(exRateData);
	}
	
		public int insertUpiValidationData(ArrayList<String> exrateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return beneValidationIntegration.insertUpiValidationData(exrateData);
	}
	
	
	public int updateUpiValidationData(ArrayList<String> exrateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return beneValidationIntegration.updateUpiValidationData(exrateData);
	}
}
