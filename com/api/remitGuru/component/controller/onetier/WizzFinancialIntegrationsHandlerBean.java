package com.api.remitGuru.component.controller.onetier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.controller.WizzFinancialIntegrationsHandler;
import com.api.remitGuru.component.domain.WizzFinancialIntegration;

public class WizzFinancialIntegrationsHandlerBean implements WizzFinancialIntegrationsHandler{

	WizzFinancialIntegration wizz = new WizzFinancialIntegration();

	@Override
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName,
			Map<String, String> requestThreadAttributes) {
		return wizz.getApiPropDetails(groupId, apiName);
	}

	@Override
	public int insertWizzApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes) {
		return wizz.insertWizzApiDetails(insData);
	}

	@Override
	public int updateWizzApiDetails(ArrayList<String> insData, Map<String, String> requestThreadAttributes) {
		return wizz.updateWizzApiDetails(insData);
	}

}
