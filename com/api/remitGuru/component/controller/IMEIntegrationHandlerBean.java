package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.ejb.SessionContext;
import com.api.remitGuru.component.domain.IMEIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;
import javax.ejb.Stateless;
import javax.ejb.Remote;

@Stateless
@Remote(IMEIntegrationHandler.class)
public class IMEIntegrationHandlerBean  implements IMEIntegrationHandler{
	private  SessionContext sessionContext = null;

	IMEIntegration ime = new IMEIntegration();
	
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return ime.getApiPropDetails(groupId, apiName);
	}
	
	public int insertIMEGetCalculation(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return ime.insertIMEGetCalculation(exRateData);
	}
	
	public int updateIMEGetCalculation(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return ime.updateIMEGetCalculation(exRateData);
	}
	

    public int insertIMECreateTxnV2(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return ime.insertIMECreateTxnV2(exRateData);
	}
	
	public int updateIMECreateTxnV2(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return ime.updateIMECreateTxnV2(exRateData);
	}
	
	 public int insertIMEGetTxnStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return ime.insertIMEGetTxnStatus(exRateData);
		}
		
	public int updateIMEGetTxnStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
				
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return ime.updateIMEGetTxnStatus(exRateData);
		}
	
	public int updateImeTransactionStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return ime.updateImeTransactionStatus(exRateData);
	}
	
    public int updateImei2cDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return ime.updateImei2cDataAndStatusCode(exRateData);
	}
    
    public int insertImeQuoteTxnDetails(ArrayList exRateData, Map<String,String> threadAttributes) {
		
  		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
  		return ime.insertImeQuoteTxnDetails(exRateData);
  	}
    
   public int updateIMECancelTxn(ArrayList exRateData, Map<String,String> threadAttributes) {
		
  		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
  		return ime.updateIMECancelTxn(exRateData);
  	}
   
   public int updateImeBenefitDataAndStatusCode(ArrayList exRateData, Map<String,String> threadAttributes) {
		
 		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
 		return ime.updateImeBenefitDataAndStatusCode(exRateData);
 	}

}