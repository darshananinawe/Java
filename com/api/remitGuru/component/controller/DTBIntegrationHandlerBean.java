package com.api.remitGuru.component.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import com.api.remitGuru.component.domain.DTBIntegration;
import com.api.remitGuru.component.util.EJBThreadUtil;
import javax.ejb.Stateless;

@Stateless
@Remote(DTBIntegrationHandler.class)
public class DTBIntegrationHandlerBean  implements DTBIntegrationHandler{
	private  SessionContext sessionContext = null;

	DTBIntegration dtb = new DTBIntegration();
	
	public HashMap<String, String> getApiPropDetails(String groupId, String apiName,Map<String, String> threadAttributes) {
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.getApiPropDetails(groupId, apiName);
	}
	public int insertDTBQueryCustomerByID(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBQueryCustomerByID(exRateData);
	}
	public int updateDTBQueryCustomerByID(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBQueryCustomerByID(exRateData);
	}
	public int insertDTBGetCustomerByNumber(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBGetCustomerByNumber(exRateData);
	}
	public int updateDTBGetCustomerByNumber(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBGetCustomerByNumber(exRateData);
	}
	public int insertDTBQuerySmsIntrigration(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBQuerySmsIntrigration(exRateData);
	}
	public int updateDTBQuerySmsIntrigration(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBQuerySmsIntrigration(exRateData);
	}
	
    public int insertDTBQueryBalanceInquiry(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBQueryBalanceInquiry(exRateData);
	}
    
    public int updateDTBQueryBalanceInquiry(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBQueryBalanceInquiry(exRateData);
	}
	
	public int insertIFTCreateTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertIFTCreateTransaction(exRateData);
	}

	public int updateIFTCreateTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateIFTCreateTransaction(exRateData);
	}
	
	public int insertDtbCurrencyExchange(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDtbCurrencyExchange(exRateData);
	}

	public int updateDtbCurrencyExchange(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDtbCurrencyExchange(exRateData);
	}
	
   public int insertDTBQueryAccount(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBQueryAccount(exRateData);
	}

	public int updateDTBQueryAccount(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBQueryAccount(exRateData);
	}
	
	public int insertDTBQueryTransactionAll(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBQueryTransactionAll(exRateData);
	}
	public int updateDTBQueryTransactionAll(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBQueryTransactionAll(exRateData);
	}
	
	//insertDTBPesalinkTxnStatus
	public int insertDTBPesalinkTxnStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBPesalinkTxnStatus(exRateData);
	}
	public int updateDTBPesalinkTxnStatus(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBPesalinkTxnStatus(exRateData);
	}
	public int insertDTBQueryTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBQueryTransaction(exRateData);
	}
	public int updateDTBQueryTransaction(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBQueryTransaction(exRateData);
	}
	public int insertDTBQueryPesalinkAcctValidate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBQueryPesalinkAcctValidate(exRateData);
	}
	public int updateDTBQueryPesalinkAcctValidate(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBQueryPesalinkAcctValidate(exRateData);
	}
	public int insertDtbPesaLinkSingleTransfer(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDtbPesaLinkSingleTransfer(exRateData);
	}
	public int updateDtbPesaLinkSingleTransfer(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDtbPesaLinkSingleTransfer(exRateData);
	}
	
   public int insertDTBQueryMpesaAndAirtelB2c(ArrayList exRateData, Map<String,String> threadAttributes)  {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBQueryMpesaAndAirtelB2c(exRateData);
	}
    
    public int updateDTBQueryMpesaAndAirtelB2c(ArrayList exRateData, Map<String,String> threadAttributes)  {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBQueryMpesaAndAirtelB2c(exRateData);
	}
		
	public int insertDtbWorldCheckAML(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDtbWorldCheckAML(exRateData);
	}
	
	public int updateDtbWorldCheckAML(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDtbWorldCheckAML(exRateData);
	}	
	
	public int insertDTBQueryWorldCheckRetriveRecord(ArrayList exRateData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBQueryWorldCheckRetriveRecord(exRateData);
	}

	public int updateDTBQueryWorldCheckRetriveRecord(ArrayList exRateData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBQueryWorldCheckRetriveRecord(exRateData);
	}
	
	public int insertDtbTxnWorldCheckDtls(ArrayList exRateData, Map<String, String> threadAttributes) {

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDtbTxnWorldCheckDtls(exRateData);
	}
	
	public int insertDTBRtgsQueryFtContract(ArrayList exRateData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.insertDTBRtgsQueryFtContract(exRateData);
	}
	 
	public int updateDTBRtgsQueryFtContract(ArrayList exRateData, Map<String,String> threadAttributes) {
				
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.updateDTBRtgsQueryFtContract(exRateData);
	}
	
	public int insertDTBSendRtgsRequest(ArrayList exRateData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.insertDTBSendRtgsRequest(exRateData);
	}
	 
	public int updateDTBSendRtgsRequest(ArrayList exRateData, Map<String,String> threadAttributes) {
				
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.updateDTBSendRtgsRequest(exRateData);
	}
	
	public int updateworldCheckRetIdenDtls(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateworldCheckRetIdenDtls(exRateData);
	}
	
	public int updateworldCheckFlag(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateworldCheckFlag(exRateData);
	}
	
	public int insertDTBUCurrencyExchange(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBUCurrencyExchange(exRateData);
   }
 
    public int updateDTBUCurrencyExchange(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBUCurrencyExchange(exRateData);
   }
    
	public int insertDTBUSmsIntegration(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBUSmsIntegration(exRateData);
  }
 
    public int updateDTBUSmsIntegration(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBUSmsIntegration(exRateData);
  }
    
    public int insertDTBUEmailIntegration(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBUEmailIntegration(exRateData);
  }
 
    public int updateDTBUEmailIntegration(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBUEmailIntegration(exRateData);
  }
    
    public int insertDtbDisbursementB2B(ArrayList exRateData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDtbDisbursementB2B(exRateData);
  }
 
    public int updateDtbDisbursementB2B(ArrayList exRateData, Map<String,String> threadAttributes) {
			
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDtbDisbursementB2B(exRateData);
  }
    
	public int insertDTBUQueryTransaction(ArrayList exRateData, Map<String,String> threadAttributes)  {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.insertDTBUQueryTransaction(exRateData);
	}
	    
	 public int updateDTBUQueryTransaction(ArrayList exRateData, Map<String,String> threadAttributes)  {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return dtb.updateDTBUQueryTransaction(exRateData);
	}
	 
	 public int insertDtbDisbursementB2W(ArrayList exRateData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.insertDtbDisbursementB2W(exRateData);
	  }
	 
	    public int updateDtbDisbursementB2W(ArrayList exRateData, Map<String,String> threadAttributes) {
				
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.updateDtbDisbursementB2W(exRateData);
	  }
	    
        public int insertDTBUGQueryAccount(ArrayList exRateData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.insertDTBUGQueryAccount(exRateData);
	  }
	 
	    public int updateDTBUGQueryAccount(ArrayList exRateData, Map<String,String> threadAttributes) {
				
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.updateDTBUGQueryAccount(exRateData);
	  }
	  
	    public int insertDtbIPRS(ArrayList exRateData, Map<String,String> threadAttributes) {
		
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.insertDtbIPRS(exRateData);
		}

		public int updateDtbIPRS(ArrayList exRateData, Map<String,String> threadAttributes) {
			
			new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
			return dtb.updateDtbIPRS(exRateData);
		}
	    
}
