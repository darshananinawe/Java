package com.api.remitGuru.component.controller;

import java.util.Map;

public interface AlfanowTransferKiaDataDaemonHandler {
	
	public String processTransferKiaData(String groupId , Map<String, String> requestThreadAttributes);
	
}
