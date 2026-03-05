package com.api.remitGuru.component.util;

import java.util.HashMap;

public class IntegrationResponseCode {

	// method to get description about specific codes depends upon type of Integration.
	public static String getCodeResponse(String code,String intName) {
		String codeResponse = null;
		HashMap codesHashMap = new HashMap();
		
		//for CDCI Integration
		if(intName.equalsIgnoreCase("CDCI")) 
		{
			 codesHashMap.put("000","Financial transaction has been approved (DCC should go ahead and complete the transaction)");
			 codesHashMap.put("111","Invalid scheme type");
			 codesHashMap.put("114","Invalid account number (DCC should reject the transaction)");
			 codesHashMap.put("115","First two digits of processing code or Function code is invalid DCC should reject the transaction");
			 codesHashMap.put("116","Insufficient funds (DCC should reject the transaction)");
			 codesHashMap.put("119","Transaction not permitted to card holder (DCC should reject the transaction)");
			 codesHashMap.put("121","Withdrawal amount limit exceeded (DCC should reject the transaction)");
			 codesHashMap.put("163","Invalid Cheque Status");
			 codesHashMap.put("180","Transfer Limit Exceeded (DCC should reject the transaction)");
			 codesHashMap.put("181","Cheques are in different books");
			 codesHashMap.put("182","Not all cheques could be stopped");
			 codesHashMap.put("183","Cheque not issued to this account");
			 codesHashMap.put("184","Requested Block operation failed since Account is closed/frozen");
			 codesHashMap.put("185","Invalid Currency/Transaction Amount");
			 codesHashMap.put("186","Block does not exist");
			 codesHashMap.put("187","Cheque Stopped");
			 codesHashMap.put("188","Invalid Rate Currency Combination");
			 codesHashMap.put("189","Cheque Book Already Issued");
			 codesHashMap.put("190","DD Already Paid");
			 codesHashMap.put("800","Network message was accepted");
			 codesHashMap.put("902","Invalid transaction (Invalid function code within network management messages) (DCC should reject the transaction)");
			 codesHashMap.put("904","Format Error (Any format related errors etc) (DCC should reject the transaction)");
			 codesHashMap.put("906","Cut-over in progress (When Stand-in Server is handing over control to FiNACLE");
			 codesHashMap.put("907","Card issuer inoperative (When BancsConnect cannot contact FiNACLE and cannot do stand-in processing )");
			 codesHashMap.put("909","System malfunction (Sent by BancsConnect for errors like database corrupted)");
			 codesHashMap.put("911","Card issuer timed out (BancsConnect contacts FiNACLE and FiNACLE times out and BancsConnect cannot do stand-in processing)");
			 codesHashMap.put("913","Duplicate transmission");
			 
			 codeResponse = (String)codesHashMap.get(code);
		}
		
		if(intName.equalsIgnoreCase("IMPS")) 
		{
			//IAI - Error Codes
			 codesHashMap.put("950","No Response from backend within specific time period. Read Time Out");
			 codesHashMap.put("952","If the Proccode or IP is not registered at ESB side");
			 codesHashMap.put("953","ISO response Parsing Failure");
			 codesHashMap.put("954","Back end down/Read Time Out");
			 codesHashMap.put("955","Generic Error/Unhandled Exception");
			 codesHashMap.put("956","Request xml validation failure");
			 codesHashMap.put("957","Response xml validation failure");
			 codesHashMap.put("958","Due to incorrect response from backend. http error");
			 codesHashMap.put("959","Zero Bytes/Blank response received from back end");
			 codesHashMap.put("960","ISO Request parsing failure");
			 codesHashMap.put("961","If service is disabled at ESB side.");
			 codesHashMap.put("967","Invalid key in the request message");
			 
			 //MMTimobile - Error Codes
			 codesHashMap.put("000","Approval");
			 codesHashMap.put("5","Insufficient data to process transaction");
			 codesHashMap.put("8","Host (CBS) offline");
			 codesHashMap.put("9","Decline");
			 codesHashMap.put("10","Decline");
			 codesHashMap.put("11","Approved (VIP)");
			 codesHashMap.put("12","Invalid transaction");
			 codesHashMap.put("13","Invalid amount");
			 codesHashMap.put("14","Invalid card number (no such number)");
			 codesHashMap.put("15","No such issuer");
			 codesHashMap.put("16","Decline");
			 codesHashMap.put("17","Customer cancellation");
			 codesHashMap.put("18","Decline");
			 codesHashMap.put("19","Decline");
			 codesHashMap.put("20","Invalid response code");
			 codesHashMap.put("21","No action taken");
			 codesHashMap.put("22","Suspected malfunction");
			 codesHashMap.put("30","Format error");
			 codesHashMap.put("31","Bank not supported by switch");
			 codesHashMap.put("33","Expired card");
			 codesHashMap.put("34","Suspected fraud");
			 codesHashMap.put("35","Card acceptor contact acquirer");
			 codesHashMap.put("36","Transaction to this bank branch is restricted as of now. Please add an alternative Bank account of the Beneficiary to enable payment.");
			 codesHashMap.put("37","Card acceptor call acquirer security");
			 codesHashMap.put("38","Suspect/Duplicate transaction");
			 codesHashMap.put("39","No credit account");
			 codesHashMap.put("40","Requested function not supported");
			 codesHashMap.put("51","Not sufficient funds");
			 codesHashMap.put("52","Decline");
			 codesHashMap.put("57","Transaction not permitted to cardholder");
			 codesHashMap.put("61","Exceeds withdrawal amount limit");
			 codesHashMap.put("62","Transaction to this bank branch is restricted as of now. Please add an alternative Bank account of the Beneficiary to enable payment.");
			 codesHashMap.put("90","Cutoff is in process");
			 codesHashMap.put("91","Transaction timed out at Beneficiary Bank It will be settled in next 5 working days");
			 codesHashMap.put("92","Invalid NBIN");
			 codesHashMap.put("94","Duplicate transmission");
			 codesHashMap.put("96","Unconfigured RC");
			 codesHashMap.put("116","Insufficient funds");
			 codesHashMap.put("830","Format Error");
			 codesHashMap.put("891","Transaction timed out at Beneficiary Bank It will be settled in next 5 working days");
			 codesHashMap.put("0M0","Verification successful but original credit transaction declined");
			 codesHashMap.put("0M1","Invalid Beneficiary Mobile Number/MMID");
			 codesHashMap.put("0M2","Amount limit Exceeded");
			 codesHashMap.put("0M3","Account blocked/Frozen");
			 codesHashMap.put("0M4","NRE Account");
			 codesHashMap.put("0M5","Account closed");
			 codesHashMap.put("0M6","Limit exceeded for member bank");
			 codesHashMap.put("0M7","Transaction not permitted for this account type");
			 codesHashMap.put("0M8","Transaction not permitted for this account type");
			 codesHashMap.put("0M9","Invalid OTP");
			 codesHashMap.put("0MG","Functionality not supported by issuing bank");
			 codesHashMap.put("0MH","OTP Transaction Limit exceeded");
			 codesHashMap.put("0MK","Beneficiary not Merchant");
			 codesHashMap.put("0ML","Beneficiary is Merchant");
			 codesHashMap.put("0MP","Functionality not supported by beneficiary bank");
			 codesHashMap.put("0MQ","Transaction not allowed as invalid payment reference");
			 codesHashMap.put("0MR","Transaction not allowed as invalid amount");
			 codesHashMap.put("0MS","Transaction not allowed as invalid remitter account number");
			 codesHashMap.put("0MU","Aadhar Number not in NPCI Database");
			 codesHashMap.put("0MV","Banks not enabled for Aadhar funds transfer");
			 codesHashMap.put("0MZ","OTP expired");
			 
		 	codeResponse = (String)codesHashMap.get(code);
		}

		if(intName.equalsIgnoreCase("FircoTrust")) 
		{
			codesHashMap.put("FFF_OK","Message Clean");
			codesHashMap.put("FFFBAD","Its a blacklisted entity.needs to be rejected");
			codesHashMap.put("FFFPEN","Hold");
			codesHashMap.put("FFFERR","Error while reading or processing");
			
			codeResponse = (String)codesHashMap.get(code);					
		}
	
		return codeResponse;		
  }
}
