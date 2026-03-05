package com.demo;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.util.RGUtil;

public class Base64 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		 
		String srd = "" , customFieldName = "" , cvnResult = "" , pasRef = "" , message = "" , avsPostcodeResult = "" , expDate = "" , amount = "" , timestamp = "" , pas_Uuid = "" , testParam = "" , authCode = "" , cardDigits = "" , avsAddressResult = "" , cardName = "" , batchId = "" , sha1hash = "" , hppFraudFilterResult = "" , cardType = "", result = "" , status = "";	
		 
		String globalPayRes = base64.decodeString("");
		

		 
		 com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
		 
		ArrayList  gloabalRes = new ArrayList();
		
		gloabalRes.add(globalPayRes);
		
		//System.out.println("gloabalRes :"+gloabalRes.toString());
		
		try
		{
			Map responseHm = trjsonp.readJSONRequestData(gloabalRes);	

			srd						= (String)responseHm.get("SRD");
			customFieldName			= (String)responseHm.get("CUSTOM_FIELD_NAME");
			cvnResult				= (String)responseHm.get("CVNRESULT");
			pasRef					= (String)responseHm.get("PASREF");
			message					= (String)responseHm.get("MESSAGE");
			avsPostcodeResult		= (String)responseHm.get("AVSPOSTCODERESULT");
			expDate					= (String)responseHm.get("EXPDATE");
			amount					= (String)responseHm.get("AMOUNT");
			timestamp				= (String)responseHm.get("TIMESTAMP");
			pas_Uuid				= (String)responseHm.get("pas_uuid");
			testParam				= (String)responseHm.get("testParam");
			authCode				= (String)responseHm.get("AUTHCODE");
			cardDigits				= (String)responseHm.get("CARDDIGITS");
			avsAddressResult		= (String)responseHm.get("AVSADDRESSRESULT");
			cardName				= (String)responseHm.get("CARDNAME");
			batchId					= (String)responseHm.get("BATCHID");
			sha1hash				= (String)responseHm.get("SHA1HASH");
			hppFraudFilterResult	= (String)responseHm.get("HPP_FRAUDFILTER_RESULT");
			cardType				= (String)responseHm.get("CARDTYPE");
			result					= (String)responseHm.get("RESULT");
			
		} 
		catch(Throwable t)
		{
			//Logger.log("Error while calling parsing json: " + gloabalRes, "API_Transactions.java", "Transactions", t, Logger.CRITICAL);
		} 
		RGUtil rg = new RGUtil();
		
		String sDob ="1996";
		System.out.println(sDob.substring(2,3));
		
		//System.out.println(rg.convertDateFormat("datetime,2021-05-22,120"));
		 //System.out.println(RGUtil.convertDateFormat("2021-05-03 21:02:42.357"));
		
		String cardNo = "4263970000005262";
		
		System.out.println(cardNo.replaceAll("\\w(?=\\w{4})","*"));
	 }

}
