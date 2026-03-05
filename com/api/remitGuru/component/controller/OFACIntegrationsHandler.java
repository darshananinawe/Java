package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface OFACIntegrationsHandler {

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertOFACData(ArrayList data, Map<String, String> requestThreadAttributes);

	public int updateOFACData(ArrayList data, Map<String, String> requestThreadAttributes);

	public Map<String, Object> screenClient(ArrayList data, Map<String, String> requestThreadAttributes);

}
