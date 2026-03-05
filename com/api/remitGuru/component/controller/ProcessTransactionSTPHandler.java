package com.api.remitGuru.component.controller;

import java.util.Map;

public interface ProcessTransactionSTPHandler {

	public int processTransactionSTP(String rgtnList, String fromStatus, String toStatus, String processName, String groupId, Map<String, String> requestThreadAttributes);
	
}
