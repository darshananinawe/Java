package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface IPQSIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int insertIPQSPhoneNumberValidation(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateIPQSPhoneNumberValidation(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertIPQSEmailVerification(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateIPQSEmailVerification(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	}
