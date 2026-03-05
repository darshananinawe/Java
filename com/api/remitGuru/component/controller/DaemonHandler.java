package com.api.remitGuru.component.controller;

import java.util.Map;

public interface DaemonHandler {
	
	public int xrTransactionStatusUpdate(String groupId,String txnStatusCode,String txnUpdatedStatus, Map<String, String> requestThreadAttributes);

}
