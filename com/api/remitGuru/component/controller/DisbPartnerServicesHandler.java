package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

public interface DisbPartnerServicesHandler {

	public ArrayList getQuoteDetails(ArrayList data, Map<String, String> requestThreadAttributes);
	
	public ArrayList processDisbursementAtTxnBooking(String groupId, String rgtn, String apiType, Map<String, String> requestThreadAttributes);
}
