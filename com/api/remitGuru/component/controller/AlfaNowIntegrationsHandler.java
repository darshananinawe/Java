package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface AlfaNowIntegrationsHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertAlfaNowData(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateAlfaNowData(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getPayoutAgents(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getPayoutAgentBranches(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> transactionInitialize(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> transactionValidation(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> transactionConfirmation(ArrayList data, Map<String, String> requestThreadAttributes);

	public ArrayList getDisbursementPayoutDetails(String groupId, String rgtn, Map<String, String> requestThreadAttributes);

	public Map<String, String> updateDisbursementPayoutStatus(String groupId, String updatedBy, String rgtn, String statusCode, String statusRemarks, ArrayList RecvRequestAltDtlsData, Map<String, String> requestThreadAttributes);

}
