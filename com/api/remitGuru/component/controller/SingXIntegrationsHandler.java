package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

public interface SingXIntegrationsHandler {

	int insertSingXDetails(ArrayList singXData, Map<String, String> requestThreadAttributes);

	int updateSingXDetails(ArrayList singXData, Map<String, String> requestThreadAttributes);

	int updateReceiverSingxStatus(ArrayList updRecData, Map<String, String> requestThreadAttributes);

	int updateSingxCustomerId(ArrayList updRecData, Map<String, String> threadRequestAttributesAsMap);
}
