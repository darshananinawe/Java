package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

public interface SourceOfFundsHandler {

	public int addSourceOfFunds(ArrayList srcFundsData, Map<String, String> requestThreadAttributes);
	
	public int modifySourceOfFunds(ArrayList srcFundsData, Map<String, String> requestThreadAttributes);
	
	public ArrayList getSourceOfFundsList(String groupId, Map<String, String> requestThreadAttributes);
	
	public ArrayList getGroupSourceOfFundsList(String groupId, String keyword, Map<String, String> requestThreadAttributes);
	
}
