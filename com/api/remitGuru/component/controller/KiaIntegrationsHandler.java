package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface KiaIntegrationsHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertKiaData(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateKiaData(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> getAccessToken(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> scanIndividual(ArrayList data, Map<String, String> requestThreadAttributes);

}
