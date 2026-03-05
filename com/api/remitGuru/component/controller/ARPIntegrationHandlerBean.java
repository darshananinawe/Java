package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import com.api.remitGuru.component.domain.ARPIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;
import javax.ejb.Stateless;

@Stateless
@Remote(ARPIntegrationHandler.class)
public class ARPIntegrationHandlerBean  implements ARPIntegrationHandler{
	private  SessionContext sessionContext = null;

	ARPIntegration dtb = new ARPIntegration();
	
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.getApiPropDetails(groupId, apiName);
	}
	

	public int insertArpCreateQuote(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertArpCreateQuote(exRateData);
	}
	
	public int updateArpCreateQuote(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateArpCreateQuote(exRateData);
	}

	public int insertArpTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertArpTransaction(exRateData);
	}
	
	public int updateArpTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateArpTransaction(exRateData);
	}
	
    public int insertArpTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertArpTransactionStatus(exRateData);
	}
	
	public int updateArpTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateArpTransactionStatus(exRateData);
	}
	
	 public int insertCreateRecipientDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.insertCreateRecipientDtls(exRateData);
		}
		
	public int updateArpCreateRecipient(ArrayList exRateData, Map<String,String> threadAttributes) {
				
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.updateArpCreateRecipient(exRateData);
		}
	
	public int insertArpQuoteTxnDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.insertArpQuoteTxnDetails(exRateData);
		}
	
	public int updateTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateTransactionStatus(exRateData);
	}
	
   public int updateArpi2cDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateArpi2cDataAndStatusCode(exRateData);
	}
   
   public int updateARPCancelTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateARPCancelTxn(exRateData);
	}
   
   public int updateArpBenefitDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateArpBenefitDataAndStatusCode(exRateData);
	}
	
   public int insertArpTransactionDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertArpTransactionDtls(exRateData);
	}
}
