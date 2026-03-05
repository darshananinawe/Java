package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface FraudCheckIntegrationsHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertFraudCheckData(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateFraudCheckData(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> transactionCheck(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> transactionUpdate(ArrayList data, Map<String, String> requestThreadAttributes);

}
