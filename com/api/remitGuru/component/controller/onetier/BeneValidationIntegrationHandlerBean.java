package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.controller.BeneValidationIntegrationHandler;
import com.api.remitGuru.component.domain.BeneValidationIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;

public class BeneValidationIntegrationHandlerBean  implements BeneValidationIntegrationHandler{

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
