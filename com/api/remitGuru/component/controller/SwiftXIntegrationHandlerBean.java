package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.ejb.Remote;
import javax.ejb.SessionContext;
import com.api.remitGuru.component.domain.SwiftXIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;
import javax.ejb.Stateless;


@Stateless
@Remote(SwiftXIntegrationHandler.class)
public class SwiftXIntegrationHandlerBean  implements SwiftXIntegrationHandler{
	private  SessionContext sessionContext = null;

	SwiftXIntegration swiftx = new SwiftXIntegration();
	
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.getApiPropDetails(groupId, apiName);
	}
	
    public int insertSwiftXCreateQuote(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.insertSwiftXCreateQuote(exRateData);
	}

    public int updateSwiftXCreateQuote(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.updateSwiftXCreateQuote(exRateData);
	}
    
   public int insertSwiftXPayment(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.insertSwiftXPayment(exRateData);
	}
    
    public int updateSwiftXPayment(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.updateSwiftXPayment(exRateData);
	}
    
   public int insertSwiftXPaymentStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.insertSwiftXPaymentStatus(exRateData);
	}
    
   public int updateSwiftXPaymentStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.updateSwiftXPaymentStatus(exRateData);
	}
   
   public int insertSwiftXQuoteTxnDetails(ArrayList txnData, Map<String, String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.insertSwiftXQuoteTxnDetails(txnData);
	}
	
	public int updateSwiftXTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.updateSwiftXTransactionStatus(exRateData);
	}
	
	 public int updateSwiftXi2cDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.updateSwiftXi2cDataAndStatusCode(exRateData);
	}
		
	public int updateSwiftXBenefitDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.updateSwiftXBenefitDataAndStatusCode(exRateData);
	}
	
	public int updateSwiftXCancelTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return swiftx.updateSwiftXCancelTxn(exRateData);
	}
}
