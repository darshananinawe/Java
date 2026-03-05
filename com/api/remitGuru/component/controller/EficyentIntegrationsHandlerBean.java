package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.EficyentIntegrations;
import com.api.remitGuru.component.util.EJBThreadUtil;

@Stateless
@Remote(EficyentIntegrationsHandler.class)
public class EficyentIntegrationsHandlerBean implements EficyentIntegrationsHandler {
	private SessionContext sessionContext = null;

	EficyentIntegrations eficyent = new EficyentIntegrations();

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.getApiPropDetails(groupId, apiName);
	}
	
	public int insertEficyentRegisterUser(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.insertEficyentRegisterUser(exRateData);
	}
	public int updateEficyentRegisterUser(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.updateEficyentRegisterUser(exRateData);
	}

	public int insertEficyentStepTwo(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.insertEficyentStepTwo(exRateData);
	}
	public int updateEficyentStepTwo(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.updateEficyentStepTwo(exRateData);
	}

	public int insertEficyentGetUserStatus(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.insertEficyentGetUserStatus(exRateData);
	}
	public int updateEficyentGetUserStatus(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.updateEficyentGetUserStatus(exRateData);
	}

	public int insertEficyentCreateQuote(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.insertEficyentCreateQuote(exRateData);
	}
	public int updateEficyentCreateQuote(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.updateEficyentCreateQuote(exRateData);
	}

	public int insertEficyentSendMoney(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.insertEficyentSendMoney(exRateData);
	}
	public int updateEficyentSendMoney(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.updateEficyentSendMoney(exRateData);
	}

	public int insertEficyentCheckTxnStatus(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.insertEficyentCheckTxnStatus(exRateData);
	}
	public int updateEficyentCheckTxnStatus(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.updateEficyentCheckTxnStatus(exRateData);
	}

	public int insertEficyentStepThree(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.insertEficyentStepThree(exRateData);
	}
	public int updateEficyentStepThree(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.updateEficyentStepThree(exRateData);
	}

	public int insertEficyentCancelTxn(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.insertEficyentCancelTxn(exRateData);
	}
	public int updateEficyentCancelTxn(ArrayList exRateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return eficyent.updateEficyentCancelTxn(exRateData);
	}
}
