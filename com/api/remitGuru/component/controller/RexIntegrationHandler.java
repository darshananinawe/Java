package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface RexIntegrationHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertRexData(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateRexData(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> statusCheck(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getExchangeRates(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> authorizeTransaction(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> sendTransaction(ArrayList data, Map<String, String> requestThreadAttributes);

}
