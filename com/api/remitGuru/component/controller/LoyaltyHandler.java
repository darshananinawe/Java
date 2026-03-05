package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.Map;

public interface LoyaltyHandler {

	public int addTxnLoyaltyDtls(ArrayList loyaltyDtls, Map<String, String> requestThreadAttributes);

	public ArrayList getLoyaltyType(String groupId, String loginId, String userId, Map<String, String> requestThreadAttributes);
	
	public ArrayList getDetailsRewards(String groupId, String userId, Map<String, String> requestThreadAttributes);

	public ArrayList getTotalBalancePoints(String groupId, String userId, Map<String, String> requestThreadAttributes);

	public String getCategeryWiseLoyalyValues(ArrayList valueData, Map<String, String> requestThreadAttributes);
}
