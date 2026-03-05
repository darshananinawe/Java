/*
 * @(#)TransactionHandlerBean.java	23-April-2012
 *
 * Copyright 2012 Auenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 */
 
package com.api.remitGuru.component.controller;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

import javax.ejb.Remote;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;

import com.api.remitGuru.component.domain.GroupCurrencyRate;
import com.api.remitGuru.component.domain.GroupFeeBreakUp;
import com.api.remitGuru.component.domain.GroupReceiverRiskLimit;
import com.api.remitGuru.component.domain.GroupRiskLimit;
import com.api.remitGuru.component.domain.GroupServiceCharge;
import com.api.remitGuru.component.domain.GroupServiceTax;
import com.api.remitGuru.component.domain.TransactionProcessor;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.webapi.service.ExchangeRate2;

/**
 * This class is a Stateless Session Bean for TransactionProcessor.java
 *
 *
 *
 * @author		Avenues
 * @version 	1.00, 23-April-2012
 */

@Stateless
@Remote(TransactionHandler.class)
public class TransactionHandlerBean implements TransactionHandler{
	
	private  SessionContext sessionContext = null;

	public TransactionDataObj getTransactionData(TransactionDataObj txnObj, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);

		 //txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);

		// if Risk Limit Compatible then get Fee & Currency Rate 
		//if(txnObj.isRiskLimitCompatible()) 
		{
			if("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
				txnObj = new GroupFeeBreakUp().computeAgentFee(txnObj);
			else if("BT".equalsIgnoreCase(txnObj.getSendGroupId()) && false)
				txnObj = new GroupFeeBreakUp().computeFeeBigDecimal(txnObj);
			else
				txnObj = new GroupFeeBreakUp().computeFee(txnObj);
			
			txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);

			if(txnObj.isFeeDefine())
			{
				if("BT".equals(txnObj.getSendGroupId()) && false) // bigdecimal change
				{
					txnObj = new GroupCurrencyRate().computeCurrencyRateBigDecimal(txnObj);
				}
				else
				{
					if("Y".equals(txnObj.getMultiRateProcPartnerApplicable()))
					{
						txnObj = new GroupCurrencyRate().computeCurrencyRateBestRate(txnObj);
					}
					else
					{
						txnObj = new GroupCurrencyRate().computeCurrencyRate(txnObj);
					}
				}
			}

			if(txnObj.isCurrencyRateDefine())
			{
				txnObj = new GroupServiceCharge().computeServiceCharge(txnObj);
				
				txnObj = new GroupServiceTax().computeDestAmtServiceTax(txnObj);
			}
		}

		return txnObj;
	}
	
	public TransactionDataObj getFixDestAmtTransactionData(TransactionDataObj txnObj, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);
			
		txnObj = new GroupServiceTax().computeFixDestAmtServiceTax(txnObj);
		
		txnObj = new GroupServiceCharge().computeFixDestAmtServiceCharge(txnObj);

		if(txnObj.isServiceChargeDefine())
		{
			txnObj = new GroupCurrencyRate().computeFixDestAmtCurrencyRate(txnObj);
			
			if(txnObj.isCurrencyRateDefine())
			{
				txnObj = new GroupFeeBreakUp().computeFixDestAmtFee(txnObj);
				
				if(txnObj.isFeeDefine())
				{
					txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
				}
			}
		}
	
		return txnObj;
	 }
	
	public TransactionDataObj getTransactionData_Outward(TransactionDataObj txnObj, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);

		txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);

		// if Risk Limit Compatible then get Fee & Currency Rate 
		//if(txnObj.isRiskLimitCompatible()) 
		{
			txnObj = new GroupFeeBreakUp().computeFee(txnObj);
			
			if(txnObj.isFeeDefine())
			{
				txnObj = new GroupServiceTax().computeDestAmtServiceTax_Outward(txnObj);
				
				txnObj = new GroupCurrencyRate().computeCurrencyRate(txnObj);
			}

			if(txnObj.isCurrencyRateDefine())
			{
				txnObj = new GroupServiceCharge().computeServiceCharge(txnObj);
				
				
			}
		}

		return txnObj;
	}
	
	public TransactionDataObj getTransactionData_Outward_2(TransactionDataObj txnObj, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);

		txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);

		// if Risk Limit Compatible then get Fee & Currency Rate 
		//if(txnObj.isRiskLimitCompatible()) 
		{
			
			
			//if(txnObj.isFeeDefine())
			{	
				txnObj.setTransactionNetAmount(txnObj.getTransactionAmount());
				
				txnObj = new GroupCurrencyRate().computeCurrencyRate(txnObj);
				
				txnObj = new GroupFeeBreakUp().computeFixDestAmtFee(txnObj);
				
				txnObj = new GroupServiceTax().computeFixDestAmtServiceTax_Outward(txnObj);
				
				txnObj = new GroupServiceCharge().computeServiceCharge(txnObj);
				
				txnObj.setTransactionAmount(""+(Double.parseDouble(txnObj.getTransactionAmount()) + Double.parseDouble(txnObj.getFeeTax()) + Double.parseDouble(txnObj.getTotalFee()) ));

			}
		}

		return txnObj;
	}
	
	public TransactionDataObj getFixDestAmtTransactionData_Outward_2(TransactionDataObj txnObj, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);
			
		txnObj = new GroupServiceCharge().computeFixDestAmtServiceCharge(txnObj);

		if(txnObj.isServiceChargeDefine())
		{
			txnObj = new GroupCurrencyRate().computeFixDestAmtCurrencyRate(txnObj);
			
			if(txnObj.isCurrencyRateDefine())
			{
				txnObj = new GroupServiceTax().computeFixDestAmtServiceTax_Outward(txnObj);
				
				txnObj = new GroupFeeBreakUp().computeFixDestAmtFee(txnObj);
				
				if(txnObj.isFeeDefine())
				{
					txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
					
					txnObj.setTransactionAmount(""+(Double.parseDouble(txnObj.getTransactionAmount()) + Double.parseDouble(txnObj.getFeeTax()) ));

				}
			}
		}
	
		return txnObj;
	 }

	public TransactionDataObj getFixDestAmtTransactionData_Outward(TransactionDataObj txnObj, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		 
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);
			
		txnObj = new GroupServiceCharge().computeFixDestAmtServiceCharge(txnObj);

		if(txnObj.isServiceChargeDefine())
		{
			txnObj = new GroupCurrencyRate().computeFixDestAmtCurrencyRate(txnObj);
			
			if(txnObj.isCurrencyRateDefine())
			{
				txnObj = new GroupServiceTax().computeFixDestAmtServiceTax_Outward(txnObj);
				
				txnObj = new GroupFeeBreakUp().computeFixDestAmtFee(txnObj);
				
				if(txnObj.isFeeDefine())
				{
					txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
				}
			}
		}
	
		return txnObj;
	 }
	
	 public TransactionDataObj processTransaction(TransactionDataObj txnObj, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		txnObj =  new TransactionProcessor().processTransaction(txnObj);
		return txnObj;
	 }
	 
	 
	 public ArrayList getPartnerTransactionIdDtls(String groupId, String partnerTransactionId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getPartnerTransactionIdDtls(groupId, partnerTransactionId);
	}
	 
	 public ArrayList getRgtnStatus(String rgtn, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getRgtnStatus(rgtn, groupId);
	}
	
	public ArrayList getSuccessfulTxn(ArrayList showUserDetails, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getSuccessfulTxn(showUserDetails);
	}
	
	public ArrayList getFERStatusLimit(ArrayList ferLimit, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getFERStatusLimit(ferLimit);
	}
	
	public ArrayList getFgdId(ArrayList showUserDetails, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getFgdId(showUserDetails);
	}
	
	public int updateTxnFeeDtls(ArrayList feeData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().updateTxnFeeDtls(feeData);
	}
	
	public int updatePayModeTypeDtls(ArrayList txnData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().updatePayModeTypeDtls(txnData);
	}	
	
	public int updatePartnerTransactionIdOfTxn(String groupId, String rgtn, String txnRefno, String extRefno, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().updatePartnerTransactionIdOfTxn(groupId, rgtn, txnRefno, extRefno);
	}
	
	public int updateSenderRiskDocRGTN(String groupId, String rgtn, String idType, String idNumber, String idExpiryDate, String idIssueDate, String placeOfIssue, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().updateSenderRiskDocRGTN(groupId, rgtn, idType, idNumber, idExpiryDate, idIssueDate, placeOfIssue);
	}
	
	public String getValidityDate(String txnCountryCode, String groupId, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getValidityDate(txnCountryCode, groupId);
	}
	
	public int  addRecordToTxnGSTDtls(ArrayList requestData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().addRecordToTxnGSTDtls(requestData);
	}
	
	public int addTxnKycDtls(ArrayList insertInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().addTxnKycDtls(insertInfo);
	}
	
	public int insertTxnKycDtlsSbm(ArrayList insertInfo, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().insertTxnKycDtlsSbm(insertInfo);
	}
	
	public int modifyFavourite(ArrayList<String> favouriteFlagData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().modifyFavourite(favouriteFlagData);
	}
	
	public int addPurposeDeclaration(ArrayList reqData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().addPurposeDeclaration(reqData);
	}
	
	public ArrayList getGlobalPayData(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getGlobalPayData(reqData);
	}
	
	public ArrayList getSenderOneToManyTxn(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getSenderOneToManyTxn(reqData);
	}
	
	public ArrayList getManySenderToOneReceiverList(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getManySenderToOneReceiverList(reqData);
	}	
	
	public ArrayList getSenderOneToManyTxnSameRecevier(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getSenderOneToManyTxnSameRecevier(reqData);
	}	
	
	public int addTransactionAdditionalDtls(ArrayList reqData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().addTransactionAdditionalDtls(reqData);
	}
	
	public int addExttransactionDtls(ArrayList reqData, Map<String,String> threadAttributes) {
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().addExttransactionDtls(reqData);
	}
	
	public ArrayList getAmountDateSpecTransactionDetails(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getAmountDateSpecTransactionDetails(reqData);
	}
	
	public ArrayList getSenderRecevierSameTransactionList(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getSenderRecevierSameTransactionList(reqData);
	}
	
	public ArrayList getAmountDateSpecInboundTxnDtls(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getAmountDateSpecInboundTxnDtls(reqData);
	}
	
	public ArrayList getSameReceiverFromDiffSenderInboundTxnDtls(ArrayList reqData, Map<String,String> threadAttributes){
		
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getSameReceiverFromDiffSenderInboundTxnDtls(reqData);
	}
	
	public String getExternalTransacvtionData(String groupId, String userId, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().getExternalTransacvtionData(groupId, userId);
	}

	public int addTxnStamentEntry(ArrayList txnData, Map<String,String> threadAttributes){

		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		return new TransactionProcessor().addTxnStamentEntry(txnData);
	}
	//Agent Module starts here
	
	public TransactionDataObj getAgentTransactionData(TransactionDataObj txnObj, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		Logger.log("Inside getAgentTransactionData Agent Transaction check isAgentTranFlag::"+txnObj.isAgentTranFlag()+":: isAgentLimitCheckFlag ::"+txnObj.isAgentLimitCheckFlag()
				+":: BankFeeFlag ::"+txnObj.isBankFeeFlag()+":: AncFeeFlag ::"+txnObj.isAncFeeFlag()+":: TlrFeeFlag ::"+txnObj.isTlrFeeFlag()+"::"
				+":: BankRateFlag ::"+txnObj.isBankRateFlag()+":: AncRateFlag ::"+txnObj.isAncRateFlag()+":: TlrRateFlag ::"+txnObj.isTlrRateFlag()+"::"
				+":: isAgentGroupServiceTaxCheckFlag ::"+txnObj.isAgentGroupServiceTaxCheckFlag()+":: isAgentGroupServiceChargeCheckFlag ::"+txnObj.isAgentGroupServiceChargeCheckFlag()+"::"
				+ ":: txnObj.getEntityId()"+txnObj.getEntityId() + ":: txnObj.getAncConversionRate()"+txnObj.getAncConversionRate()
				, "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.INFO, txnObj.getSendGroupId());
		
		txnObj.setTxnErrCode(null);
		txnObj.setTxnErrMsg(null);
		txnObj.setTxnErrParam(null);
		
		//setting agent txn flag true as this method will be used for only agents
		txnObj.setAgentTranFlag(true);
		
		
		Logger.log("After Agent Transaction check isAgentTranFlag::"+txnObj.isAgentTranFlag() + " \n  txnObj.getAncConversionRate()"+txnObj.getAncConversionRate(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());

		if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
			Logger.log("\n 394 txnObj.getInterimConversionRate():"+txnObj.getInterimConversionRate()+ " txnObj.getSendInterimConversionRate() :" + txnObj.getSendInterimConversionRate(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());

		
		//Do we need this flag
		//GroupRiskLimit block starts
		if (!"ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
		{ 
			if(txnObj.isAgentTranFlag())
			{
				if(true) //txnObj.isAgentLimitCheckFlag())
				{
					txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
				}
				else
				{
					//Might need changes in future if need to subDivide limit on Agency Basis
					//Set the Values manually in tranDatObj
					txnObj.setRiskLimitCompatible(true);
					txnObj.setSenderRiskLimitCompatible(true);
					txnObj.setAmountInRange(true);
					txnObj.setRiskLimitDefine(true);
				}
			}
			else
			{
				txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
			}
		}
		//GroupRiskLimit block ends

		/*
		try{
		
			//GroupReceiverRiskLimit block Start
			if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
				Logger.log("\n 438 txnObj.isAgentTranFlag(): "+txnObj.isAgentTranFlag() , "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());

				if (txnObj.isAgentTranFlag()) {
					if (true) // txnObj.isAgentLimitCheckFlag())
					{
						txnObj = new GroupReceiverRiskLimit().computeReceiverRiskLimit(txnObj);
					} else {
						// Might need changes in future if need to subDivide limit on Agency Basis
						// Set the Values manually in tranDatObj
						//txnObj.setRiskLimitCompatible(true);
						//txnObj.setSenderRiskLimitCompatible(true);
						//txnObj.setAmountInRange(true);
						//txnObj.setRiskLimitDefine(true);
					}
				} else {
					txnObj = new GroupReceiverRiskLimit().computeReceiverRiskLimit(txnObj);
				}
			}
			//GroupReceiverRiskLimit block End
		}
		catch(Exception e)
		{
			Logger.log("Error while calling computeReceiverRiskLimit : for recvnickname : "+txnObj.getRecvNickName(), "TransactionHandlerBean.java", "TransactionHandlerBean", e, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		*/
		

		if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
			Logger.log("\n 423 txnObj.getInterimConversionRate():"+txnObj.getInterimConversionRate()+ " txnObj.getSendInterimConversionRate() :" + txnObj.getSendInterimConversionRate(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());

		
		// if Risk Limit Compatible then get Fee & Currency Rate 
		//if(txnObj.isRiskLimitCompatible()) 
		{
			//GroupFeeBreakUp block starts
			if(txnObj.isAgentTranFlag())
			{
				txnObj = new GroupFeeBreakUp().computeAgentFee(txnObj);
			}
			else
			{
				txnObj = new GroupFeeBreakUp().computeFee(txnObj);
			}
			//GroupFeeBreakUp block ends
			
			if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
				Logger.log("\n 441 txnObj.getInterimConversionRate():"+txnObj.getInterimConversionRate()+ " txnObj.getSendInterimConversionRate() :" + txnObj.getSendInterimConversionRate() + "\n Before method Calling of computeAgentCurrencyRate() *** txnObj.getAncConversionRate()*** :"+txnObj.getAncConversionRate() + "\n *** txnObj.isAgentTranFlag() :" + txnObj.isAgentTranFlag(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());
			
			//GroupCurrencyRate block starts
			if(txnObj.isFeeDefine())
			{
				if(txnObj.isAgentTranFlag())
				{
					txnObj = new GroupCurrencyRate().computeAgentCurrencyRate(txnObj);
				}
				else
				{
					txnObj = new GroupCurrencyRate().computeCurrencyRate(txnObj);
				}
			}
			//GroupCurrencyRate block ends
			if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
				txnObj.setAgentTranFlag(false);  // YASH/ROBIN 
				Logger.log("\n 506 txnObj.getInterimConversionRate():"+txnObj.getInterimConversionRate()+ " txnObj.getSendInterimConversionRate() :" + txnObj.getSendInterimConversionRate()+"\n*** getLimitSendAmount:-"+txnObj.getLimitSendAmount()+ "\nAfter method Calling of computeAgentCurrencyRate()  *** txnObj.getAncConversionRate()*** :"+txnObj.getAncConversionRate(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());
			//*** Start of Compute Risk Limit for Sender 

				if(txnObj.isAgentTranFlag())
				{
					if(true) //txnObj.isAgentLimitCheckFlag())
					{
						txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
					}
					else
					{
						//Might need changes in future if need to subDivide limit on Agency Basis
						//Set the Values manually in tranDatObj
						txnObj.setRiskLimitCompatible(true);
						txnObj.setSenderRiskLimitCompatible(true);
						txnObj.setAmountInRange(true);
						txnObj.setRiskLimitDefine(true);
					}
				}
				else
				{
					txnObj = new GroupRiskLimit().computeRiskLimit(txnObj);
				}
			
		//***End of Compute Risk Limit for Sender 		
			}

			if(txnObj.isCurrencyRateDefine())
			{
				//GroupServiceCharge block starts
				if(txnObj.isAgentTranFlag())
				{
					//if(txnObj.isAgentGroupServiceChargeCheckFlag()) 
					if(true)
					{
						txnObj = new GroupServiceCharge().computeServiceCharge(txnObj);
					}
					else
					{
						txnObj.setServiceChargeDefine(true);
						txnObj.setFircFee("0");
						txnObj.setServiceChargeFlatPercFlag("F");
						txnObj.setMerchServiceChargeFlatPercFlag("F");
						txnObj.setTotalServiceCharge("0");
					}
				}
				else 
				{
					txnObj = new GroupServiceCharge().computeServiceCharge(txnObj);
				}
				//GroupServiceCharge block ends
				if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
					Logger.log("\n 485 txnObj.getInterimConversionRate():"+txnObj.getInterimConversionRate()+ " txnObj.getSendInterimConversionRate() :" + txnObj.getSendInterimConversionRate(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());

				
				if("ALN".equals(txnObj.getSendGroupId()))
				{
					try {
						Logger.log("\n 361 Calling start computeBackendCharges", "TransactionHandlerBean.java", "backendCharges", null, Logger.INFO, txnObj.getSendGroupId());
						ExchangeRate2 exrateObj2 = new ExchangeRate2();
						exrateObj2.computeBackendCharges(txnObj);
						Logger.log("\n 364 Calling end computeBackendCharges", "TransactionHandlerBean.java", "backendCharges", null, Logger.INFO, txnObj.getSendGroupId());
					 }
					 catch(Throwable t)
					 {
						 Logger.log("\n 478 Error while Calling computeBackendCharges", "TransactionHandlerBean.java", "TransactionHandlerBean", t, Logger.CRITICAL, txnObj.getSendGroupId());
						 Logger.log("\n 478 Error while Calling computeBackendCharges", "TransactionHandlerBean.java", "backendCharges", t, Logger.CRITICAL, txnObj.getSendGroupId());
					 }
				}
				if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
					Logger.log("\n 502 txnObj.getInterimConversionRate():"+txnObj.getInterimConversionRate()+ " txnObj.getSendInterimConversionRate() :" + txnObj.getSendInterimConversionRate(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());

				//GroupServiceTax block starts
				if(txnObj.isAgentTranFlag())
				{
					//if(txnObj.isAgentGroupServiceTaxCheckFlag()) 
					if(true)
					{
						txnObj = new GroupServiceTax().computeDestAmtServiceTax(txnObj);
					}
					else
					{
						//Might need changes in future if need to subDivide limit on Agency Basis
						//Set the Values manually in tranDatObj
						/*txnObj.setEduCessFlatPercFlag(eduCessFlatPercFlag);
						txnObj.setEduCessTax(eduCessTaxAmt);
						txnObj.setHighEduCessFlatPercFlag(highEduCessFlatPercFlag);
						txnObj.setHighEduCessTax(highEduCessTaxAmt);
						txnObj.setMaxServTaxAllowedApplicable(maxServTaxAllowedApplicable);
						txnObj.setMaxServTaxAllowed(maxServTaxAllowed);
						txnObj.setServTax(servTaxAmt);*/
						
						txnObj.setServiceTaxDefine(true);
					}
				}
				else 
				{
					txnObj = new GroupServiceTax().computeDestAmtServiceTax(txnObj);
				}
				//GroupServiceTax block ends
			}
			
			if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
				Logger.log("\n 536 txnObj.getInterimConversionRate():"+txnObj.getInterimConversionRate()+ " txnObj.getSendInterimConversionRate() :" + txnObj.getSendInterimConversionRate(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());

			
			/*if("ALN".equals(txnObj.getSendGroupId()))
			{
				try {
					Logger.log("\n 468 Calling start computeBackendCharges", "TransactionHandlerBean.java", "backendCharges", null, Logger.INFO, txnObj.getSendGroupId());
					ExchangeRate2 exrateObj2 = new ExchangeRate2();
					exrateObj2.computeBackendCharges(txnObj);
					Logger.log("\n 471 Calling end computeBackendCharges", "TransactionHandlerBean.java", "backendCharges", null, Logger.INFO, txnObj.getSendGroupId());
				 }
				 catch(Throwable t)
				 {
					 Logger.log("\n 478 Error while Calling computeBackendCharges", "TransactionHandlerBean.java", "TransactionHandlerBean", t, Logger.CRITICAL, txnObj.getSendGroupId());
					 Logger.log("\n 478 Error while Calling computeBackendCharges", "TransactionHandlerBean.java", "backendCharges", t, Logger.CRITICAL, txnObj.getSendGroupId());
				 }
			}*/
			
		}
		
		try{
			
			//GroupReceiverRiskLimit block Start
			if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId())) {
				Logger.log("\n 606 txnObj.isAgentTranFlag(): "+ txnObj.isAgentTranFlag() + " txnObj.getTransactionDestinationAmount: " + txnObj.getTransactionDestinationAmount()  , "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());

				if (txnObj.isAgentTranFlag()) {
					if (true) // txnObj.isAgentLimitCheckFlag())
					{
						txnObj = new GroupReceiverRiskLimit().computeReceiverRiskLimit(txnObj);
					} else {
						// Might need changes in future if need to subDivide limit on Agency Basis
						// Set the Values manually in tranDatObj
						//txnObj.setRiskLimitCompatible(true);
						//txnObj.setSenderRiskLimitCompatible(true);
						//txnObj.setAmountInRange(true);
						//txnObj.setRiskLimitDefine(true);
					}
				} else {
					txnObj = new GroupReceiverRiskLimit().computeReceiverRiskLimit(txnObj);
				}
			}
			//GroupReceiverRiskLimit block End
		}
		catch(Exception e)
		{
			Logger.log("Error while calling computeReceiverRiskLimit : for recvnickname : "+txnObj.getRecvNickName(), "TransactionHandlerBean.java", "TransactionHandlerBean", e, Logger.CRITICAL, txnObj.getSendGroupId());
		}
		
		if ("ALN".equalsIgnoreCase(txnObj.getSendGroupId()))
			Logger.log("\n 556 txnObj.getInterimConversionRate():"+txnObj.getInterimConversionRate()+ " txnObj.getSendInterimConversionRate() :" + txnObj.getSendInterimConversionRate(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.DEBUG, txnObj.getSendGroupId());


		return txnObj;
	}
	
	//Agent Module ends here
	
	/*
	* This method will set all the parameters for a transaction 
	* and calls the processTransaction method.
	* @param String array which will contain transaction data in the below mentioned format.
	* @returns String array which contains rgtn,status and remark.
	*/
	 public String[] bookTransaction(String[] txnDtls, Map<String,String> threadAttributes) {
		 
		new EJBThreadUtil().setThreadRequestAttributesFromMap(threadAttributes);
		
		 TransactionDataObj txnDataObj = new TransactionDataObj();

		 String[] resultAL		= new String[5] ;
		 String rgtn				= null;		
		 StringBuffer txnFormat	= new StringBuffer();		
		
		 resultAL[0]				= null; //rgtn

		 Logger.log("bookTransaction :: Transaction Data-->\n"
			+"\n1-GroupId	::"+txnDtls[1]
			+"\n2-UserId	::"+txnDtls[2]
			+"\n3-LoginId	::"+txnDtls[3]
			+"\n4-RoleId	::"+txnDtls[4]
			+"\n5-Sender country code	::"+txnDtls[5]
			+"\n6-Sender currency code	::"+txnDtls[6]
			+"\n7-Receiver country code	::"+txnDtls[7]
			+"\n8-Receiver currency code	::"+txnDtls[8]				
			+"\n9-Sendmode code	::"+txnDtls[9]
			+"\n10-Program code	::"+txnDtls[10]
			+"\n11-Receiver group Id	::"+txnDtls[11]
			+"\n12-Receiver User Id	::"+txnDtls[12]
			+"\n13-Receiver Login Id::"+txnDtls[13]
			+"\n14-Receiver Role Id::"+txnDtls[14]
			+"\n15-Receiver NickName::"+txnDtls[15]
			+"\n16-Transaction Amount::"+txnDtls[16]
			+"\n17-Account Id::"+txnDtls[17]
			+"\n18-Routing number::"+txnDtls[18]
			+"\n19-account number::"+txnDtls[19]
			+"\n20-account type::"+txnDtls[20]
			+"\n21-bank name::"+txnDtls[21]
			+"\n22-account holder::"+txnDtls[22]			
			+"\n23-Txn purpose	::"+txnDtls[23]
			+"\n24-Txn personal message	::"+txnDtls[24]
			+"\n25-Status	::"+txnDtls[25]
			+"\n26-Role name of sender	::"+txnDtls[26]
			+"\n27-Role type of sender	::"+txnDtls[27]
			+"\n28-Role name of receiver	::"+txnDtls[28]
			+"\n29-Role type of receiver	::"+txnDtls[29]
			+"\n30-Receive mode code	::"+txnDtls[30]
			+"\n31-Registered Account	::"+txnDtls[31]
			+"\n32-Verified ACH Account	::"+txnDtls[32]
			+"\n33-Transaction Type	::"+txnDtls[33]
			+"\n34-Group txn id	::"+txnDtls[34]
			+"\n35-Daemon IP Address::"+txnDtls[35]
			+"\n36-Bank Branch(WIRE/CIP/IBTR)::"+txnDtls[36]
			+"\n37-PromoCode::"+txnDtls[37]
			+"\n38-exchangeRate::"+txnDtls[38]
			+"\n39-groupTxnSpread::"+txnDtls[39]
			+"\n40-isGroupSpreadApplicable::"+txnDtls[40]
			+"\n41-rgTxnSpread::"+txnDtls[41]
			+"\n42-isRGSpreadApplicable::"+txnDtls[42]
			+"\n43-totalspread::"+txnDtls[43]
			+"\n44-flatPercFlag::"+txnDtls[44]
			+"\n45-fixedRate::"+txnDtls[45], "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.INFO, (String)txnDtls[1]);
		
		 if(txnDtls.length >= 37)
		 {											
			 if(txnDtls[9].equals("ACH") || txnDtls[9].equals("PAD"))
			 {
				 //Set ACH Account Details
				 txnDataObj.setAchAccId(txnDtls[17]);//account id
				 txnDataObj.setAchAccountHolder(txnDtls[22]);//account holder
				 txnDataObj.setAchBankName(txnDtls[21]);//bank name
				 txnDataObj.setRoutingNo(txnDtls[18]);//routing number
				 txnDataObj.setAchAccountNo(txnDtls[19]);//account number
				 txnDataObj.setAchAccountType(txnDtls[20]);//account type
				 txnDataObj.setAchRecordStatus(txnDtls[31]);//Registered Account
				 txnDataObj.setIsAccountVerified(txnDtls[32]);	//Verified ACH Account
			 }
			 else if("CIP".equals(txnDtls[9]) || "IBTR".equals(txnDtls[9]) || "WIRE".equals(txnDtls[9]))
			 {
				 txnDataObj.setSenderBankName(txnDtls[21]);
				 txnDataObj.setSenderAccountNo(txnDtls[19]);
				 txnDataObj.setSenderBankBranch(txnDtls[36]);
			 }
			 
			 //Set Sender Details
			 txnDataObj.setSendGroupId(txnDtls[1]);//group id of sender
			 txnDataObj.setSendLoginId(txnDtls[3]);//login id of sender
			 txnDataObj.setSendUserId(txnDtls[2]);//user id of sender
			 txnDataObj.setSendRoleId(txnDtls[4]);//role id of sender
			 txnDataObj.setSendRoleName(txnDtls[26]);//role name of sender
			 txnDataObj.setSendRoleType(txnDtls[27]);//role type of sender
			 
			 //Set Receiver Details
			 txnDataObj.setRecvGroupId(txnDtls[11]);//group id of receiver
			 txnDataObj.setRecvUserId(txnDtls[12]);//user id of receiver
			 txnDataObj.setRecvLoginId(txnDtls[13]);//login id of receiver
			 txnDataObj.setRecvNickName(txnDtls[15]);//nickname of receiver
			 txnDataObj.setRecvRoleId(txnDtls[14]);//role id of receiver
			 txnDataObj.setRecvRoleType(txnDtls[29]);//role type of receiver
			 
			 //Set Transaction Details
			 txnDataObj.setIpAddress(txnDtls[35]);//Daemon IP Address
			 txnDataObj.setWebName(EnvProperties.getValue("WEB_NAME"));//Server Name
			 
			 txnDataObj.setTxnType(txnDtls[33]);//Transaction Type
			 txnDataObj.setSendCountryCode(txnDtls[5]);//sender country code
			 txnDataObj.setSendCurrencyCode(txnDtls[6]);//sender currency code
			 txnDataObj.setRecvCountryCode(txnDtls[7]);//receiver country code
			 txnDataObj.setRecvCurrencyCode(txnDtls[8]);//receiver currency code
			 txnDataObj.setTransactionAmount(txnDtls[16]);//txn amount

			 if(txnDataObj.getTransactionAmount() == null)
				 txnDataObj.setTransactionAmount("0");

			 txnDataObj.setSendModeCode(txnDtls[9]);//sendmode code

			 txnDataObj.setTransactionPurpose(txnDtls[23]);//txn purpose
			 txnDataObj.setTransactionPersonalMessage(txnDtls[24]);//txn personal message

			 txnDataObj.setReceiveModeCode(txnDtls[30]);//receive mode code

			 txnDataObj.setGroupTransactionId(txnDtls[34]);//group txn id
			 txnDataObj.setProgramCode(txnDtls[10]);//program code
			 
			 txnDataObj.setPromoCode(txnDtls[37]);//promoCode
			
			 if(("Y").equals(txnDtls[45]))//fixedRate flag
			 {
				 txnDataObj.setFixConversionRateDefine(true);
				 txnDataObj.setFixConversionRate(txnDtls[38]);				 
				 txnDataObj.setFixCurrRateFlatPercFlag(txnDtls[44]);
				 txnDataObj.setFixGroupTxnSpread(txnDtls[39]);
				 txnDataObj.setFixIsGroupSpreadApplicable(txnDtls[40]);
				 txnDataObj.setFixIsMerchSpreadApplicable("N");
				 txnDataObj.setFixIsRGSpreadApplicable(txnDtls[42]);
				 txnDataObj.setFixMerchTxnSpread("0");
				 txnDataObj.setFixRgTxnSpread(txnDtls[41]);
				 txnDataObj.setFixTotalSpread(txnDtls[43]);
				 txnDataObj.setFixTxnSpread1("0");
				 txnDataObj.setFixTxnSpread2("0");
			 }
			 else
			 {
				 txnDataObj.setFixConversionRateDefine(false);
			 }
				 
			 boolean isRiskLimitCompatible = false;
										
			 try
			 {
				 if(txnDtls[1].equals("ALN"))
					 getAgentTransactionData(txnDataObj, threadAttributes);
				 else
					 getTransactionData(txnDataObj, threadAttributes);
				 
				 isRiskLimitCompatible = txnDataObj.isRiskLimitCompatible();			
			 }
			 catch(Throwable t)
			 {
				 resultAL[1] = "F";
				 resultAL[2] = "000|Error in bookTransaction :: getTransactionData()|null";
				 Logger.log("bookTransaction  -->  Error in getTransactionData()", "TransactionHandlerBean.java", "TransactionHandlerBean", t, Logger.CRITICAL, (String)txnDtls[1]);
			 }

			 Logger.log("bookTransaction  -->  Login ID : "  + txnDtls[3] + "\n" + "isRiskLimitCompatible : " + isRiskLimitCompatible + "\n" + "txnDataObj.isFeeDefine() : " + txnDataObj.isFeeDefine() + "\n" + "txnDataObj.isCurrencyRateDefine() : " + txnDataObj.isCurrencyRateDefine() + "\n" + "txnDataObj.isServiceChargeDefine() : " + txnDataObj.isServiceChargeDefine() + "\n" + "txnDataObj.getTxnErrCode() : " + txnDataObj.getTxnErrCode() + "\n" + "txnDataObj.getTxnErrMsg() : " + txnDataObj.getTxnErrMsg(), "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.INFO, (String)txnDtls[1]);

			 if(isRiskLimitCompatible)
			 {
				 if(txnDataObj.isFeeDefine() && txnDataObj.isCurrencyRateDefine() && txnDataObj.isServiceChargeDefine() && (txnDataObj.getTxnErrCode() == null || txnDataObj.getTxnErrCode().equals("")))
				 {		
					 try{
						 processTransaction(txnDataObj, threadAttributes);
					 }
					 catch(Throwable t)
					 {
						 Logger.log("bookTransaction  --> Error in processing the transaction!", "TransactionHandlerBean.java", "TransactionHandlerBean", t, Logger.CRITICAL, (String)txnDtls[1]);
					 }
					 
					 rgtn = txnDataObj.getRgtn();
					 
					 if(rgtn != null && !rgtn.equals("0"))
					 {
						 resultAL[0] = rgtn;
						 resultAL[1] = "S";
						 resultAL[2] = "Successful";
						 resultAL[3] = txnDataObj.getTxnRefNumber()!=null ? txnDataObj.getTxnRefNumber() : "";
					 }
					 else
					 {
						 resultAL[1] = "F";					
						 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
								 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
								 + txnDataObj.getTxnErrParam().toString();
					 }
				 }
				 else
				 {
					 resultAL[1] = "F";			
					 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
							 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
							 + txnDataObj.getTxnErrParam().toString();
				 }
			 }
			 else
			 {
				 resultAL[1] = "F";		
				 resultAL[2] = txnDataObj.getTxnErrCode()==null ? "0" : txnDataObj.getTxnErrCode() + "|" 
						 + txnDataObj.getTxnErrMsg()==null ? "" : txnDataObj.getTxnErrMsg() + "|" 
						 + txnDataObj.getTxnErrParam().toString();
			 }		
			
			 Logger.log("bookTransaction  --> : rgtn : " + resultAL[0] + " resultAL[1] : " + resultAL[1] + " resultAL[2] : " + resultAL[2] + " resultAL[3] : " + resultAL[3], "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.INFO, (String)txnDtls[1]);			 
		 }
		 else
		 {
			 Logger.log("bookTransaction  --> Length of array passed is not 37 : Data Not Sent in specified format." , "TransactionHandlerBean.java", "TransactionHandlerBean", null, Logger.INFO, (String)txnDtls[1]);
		 }

		 return resultAL;		
	 }

	 //--------------- END OF BUSINESS METHODS ------------------------
		
	//Implementing SessionBeanInterface methods.....//
	public void setSessionContext(SessionContext sessionCtx) throws javax.ejb.EJBException, RemoteException	{
		this.sessionContext = sessionCtx;
	}	
	
	//Serialization of BeanObject is to be done here.....//
	private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
		//write non-serializable attributes here
		out.defaultWriteObject();
	}
	
	private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
		//read non-serializable attributes here
		in.defaultReadObject();
	}
	// serialization done //
	
	/**
	 * Used to print the String representation of this object.
	 *
	 */
	public String toString () {
	
	    return "TransactionHandlerBean -- Stateless Session Bean.";
	}
		
}
