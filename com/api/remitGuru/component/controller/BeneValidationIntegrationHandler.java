package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface BeneValidationIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

    public int insertNameMatchWithPercentage(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateNameMatchWithPercentage(ArrayList exRateData, Map<String, String> requestThreadAttributes); 

    public int insertIMPSNameEquiry(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateIMPSNameEquiry(ArrayList exRateData, Map<String, String> requestThreadAttributes); 

	public int insertUpiValidationData(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);

	public int updateUpiValidationData(ArrayList<String> exrateData, Map<String, String> threadRequestAttributesAsMap);


}
