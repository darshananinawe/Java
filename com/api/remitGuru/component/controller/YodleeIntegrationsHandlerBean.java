package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.YodleeIntegrations;
import com.api.remitGuru.component.util.EJBThreadUtil;



@Stateless
@Remote(YodleeIntegrationsHandler.class)
public class YodleeIntegrationsHandlerBean implements YodleeIntegrationsHandler {

	private  SessionContext sessionContext = null;

	YodleeIntegrations yodlee = new YodleeIntegrations();
	
	
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.getApiPropDetails(groupId, apiName);
	}
	
	public int insertYodleeCobData(ArrayList yodleeCOBData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.insertYodleeCobData(yodleeCOBData);
	}
	
	public int updateCobrandDetails(ArrayList yodleeData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.updateCobrandDetails(yodleeData);
	}
	
	public ArrayList geACHAccDetails(String achAccId, String groupId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.geACHAccDetails(achAccId,groupId);
	}
	
	public int insertYodleeData(ArrayList senderData, Map<String,String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.insertYodleeData(senderData);
	}
	
	public int updateYodleeData(ArrayList yodleeData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.updateYodleeData(yodleeData);
	}
	
	public ArrayList getTxnYodleeData(String groupId, String userId, String achAccId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.getTxnYodleeData(groupId, userId, achAccId);
	}
	
	public int getTxnYodleeAttemptCount(String groupId, String userId, String achAccId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.getTxnYodleeAttemptCount(groupId, userId, achAccId);
	}
	
	public int updateYodleeResponseData(ArrayList yodleeData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.updateYodleeResponseData(yodleeData);
	}
	
	public int insertGenTokenData(ArrayList<String> exrateData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.insertGenTokenData(exrateData);
	}
	
	public int updateGenTokenData(ArrayList<String> exrateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.updateGenTokenData(exrateData);
	}

	public int insertYodleeDtls(ArrayList<String> exrateData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.insertYodleeDtls(exrateData);
	}

	public int updateYodleeCallbackResponseDtls(ArrayList<String> exrateData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.updateYodleeCallbackResponseDtls(exrateData);
	}

	public int insertGetVerifiedAccounts(ArrayList<String> exrateData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.insertGetVerifiedAccounts(exrateData);
	}

	public int updateGetVerifiedAccounts(ArrayList<String> exrateData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.updateGetVerifiedAccounts(exrateData);
	}

	public int insertGetAccountDetails(ArrayList<String> exrateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.insertGetAccountDetails(exrateData);
	}

	public int updateGetAccountDetails(ArrayList<String> exrateData, Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.updateGetAccountDetails(exrateData);
	}

	public int insertYodProviderIdIntDtls(ArrayList<String> exrateData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.insertYodProviderIdIntDtls(exrateData);
	}

	public int updateYodProviderIdIntDtls(ArrayList<String> exrateData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.updateYodProviderIdIntDtls(exrateData);
	}

	public ArrayList<String[]> getProviderList(String groupId, String countryCode, String keyword,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.getProviderList(groupId,countryCode,keyword);
	}
	
	public ArrayList<String[]> getYodleeProviderDetails(String groupId, String countryCode, String providerId,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.getYodleeProviderDetails(groupId,countryCode,providerId);
	}
	
	public int getYodleeAcctVerAttemptCount(String groupId, String userId, String achAccId, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.getYodleeAcctVerAttemptCount(groupId, userId, achAccId);
	}

	public ArrayList<String[]> getYodleeIdDetails(String groupId, String userId, String yodleeId,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.getYodleeIdDetails(groupId,userId,yodleeId);
	}
	
	public int updateAchIdAgaintsYodleeId(ArrayList<String> exrateData,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return yodlee.updateAchIdAgaintsYodleeId(exrateData);
	}
}
