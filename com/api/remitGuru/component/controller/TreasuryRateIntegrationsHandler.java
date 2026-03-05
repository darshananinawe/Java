package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface TreasuryRateIntegrationsHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertTreasuryRateData(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateTreasuryRateData(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getRateDetails(ArrayList data, Map<String, String> requestThreadAttributes);

}
