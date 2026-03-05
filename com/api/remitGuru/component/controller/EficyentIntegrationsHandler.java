package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public interface EficyentIntegrationsHandler {

	public HashMap<String,String> getApiPropDetails(String groupId, String apiName, Map<String, String> requestThreadAttributes);

	public int insertEficyentRegisterUser(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	public int updateEficyentRegisterUser(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertEficyentStepTwo(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	public int updateEficyentStepTwo(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertEficyentGetUserStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	public int updateEficyentGetUserStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertEficyentCreateQuote(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	public int updateEficyentCreateQuote(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertEficyentSendMoney(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	public int updateEficyentSendMoney(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertEficyentCheckTxnStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	public int updateEficyentCheckTxnStatus(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertEficyentStepThree(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	public int updateEficyentStepThree(ArrayList exRateData, Map<String, String> requestThreadAttributes);

	public int insertEficyentCancelTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
	public int updateEficyentCancelTxn(ArrayList exRateData, Map<String, String> requestThreadAttributes);
}
