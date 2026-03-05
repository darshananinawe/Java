package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface ViAmericaIntegrationHandler {

	public ArrayList getSenderDetails(String userId, String groupId, Map<String, String> requestThreadAttributes);

	public int insertViaDetails(ArrayList viaData, Map<String, String> requestThreadAttributes);

	public int updateViaDetails(ArrayList viaData, Map<String, String> requestThreadAttributes);

	public HashMap<String, String> getApiPropDetails(String groupId, String apiname, Map<String, String> requestThreadAttributes);

	public ArrayList getReceiverDetails(String userId, String groupId, String nickName,Map<String, String> requestThreadAttributes);

	public int updateViAmericaReceiverId(ArrayList viaData, Map<String, String> requestThreadAttributes);
	
	public String getViaAmericaTransactionId(ArrayList txnData, Map<String, String> requestThreadAttributes);

	public int deleteViaDetails(ArrayList viaData, Map<String, String> requestThreadAttributes);

	public String getCookieDetails(String apiName, String userId, String groupId, Map<String, String> requestThreadAttributes);

	public int updateCookieDetails(ArrayList viaData, Map<String, String> requestThreadAttributes);

	public String getClientHeadersDetails(String apiName, String userId, String groupId, Map<String, String> requestThreadAttributes);

	public int insertViaPagosDetails(ArrayList viaData, Map<String, String> requestThreadAttributes);

	public int updateViaPagosDetails(ArrayList viaData, Map<String, String> requestThreadAttributes);

	public String getViapagosDetails(ArrayList viaData, Map<String, String> requestThreadAttributes);

	public int updateViaDetailsInfo(ArrayList viaData, Map<String, String> requestThreadAttributes);

	public int insertViaDetails_activity(ArrayList viaData, Map<String, String> requestThreadAttributes);

	public int updateViaDetails_activity(ArrayList viaData, Map<String, String> requestThreadAttributes);
}
