package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public interface TabapayIntegrationHandler {
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);
	
	public int insertTabapayQueryCard(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTabapayQueryCard(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertTabapayCreateAccountCard(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTabapayCreateAccountCard(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertTabapaySecureInitialize(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTabapaySecureInitialize(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertTabapaySecureLookup(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTabapaySecureLookup(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int insertTabapaySecureAuthenticate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	public int updateTabapaySecureAuthenticate(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	
	}
