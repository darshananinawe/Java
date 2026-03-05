package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("rawtypes")
public interface Q2IntegrationHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertQ2Data(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateQ2Data(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getAccessToken(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getAccountList(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> addFundsTransfer(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateQ2TransactionDetails(ArrayList data, Map<String, String> requestThreadAttributes);

}
