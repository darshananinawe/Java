package com.api.remitGuru.component.controller;

import java.util.Map;

public interface AlfanowDaemonsHandler {
	
	public String callGetTxnHistoryCount(String groupId ,int durationInMins , Map<String, String> requestThreadAttributes);

	public String compalianceTxnAlertSms(String groupId ,int durationInMins , Map<String, String> requestThreadAttributes);
}
