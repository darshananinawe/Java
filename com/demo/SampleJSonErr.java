package com.demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EnvProperties;

public class SampleJSonErr {
	
	

	public static void main(String args[]) {
		String res = "{  \"StatusName\": \"PENDING RELEASE\",  \"StatusId\": \"R\",  \"TfPin\": \"33TF136820734\",  \"TransactionDate\": \"2022-02-24T16:56:03.477-05:00\",  \"CanBeCancelled\": true,  \"RequiresPreAml\": false,  \"RequiresPostAml\": false,  \"Sender\": {    \"Name\": \"RAHUL INJAMURI\",    \"Address\": \"FLAT VILLA 22 BLDG 685 RD 2011\",    \"ZipCode\": \"1234\",    \"PhoneMobile\": \"919234567890\",    \"IsIndividual\": true,    \"CountryIsoCode\": \"BH\",    \"CountryName\": \"BAHRAIN\",    \"StateId\": \"BH010\",    \"CityName\": \"AL-MANAMAH\",    \"CityId\": 112247,    \"TypeOfId\": \"CP\",    \"IdNumber\": \"879320354\",    \"IdExpiryDate\": \"2022-12-01T00:00:00.000-05:00\",    \"DateOfBirth\": \"2000-02-24T00:00:00.000-05:00\",    \"NationalityIsoCode\": \"BH\",    \"SenderId\": 8970787  },  \"Receiver\": {    \"FullName\": \"RAHUL INJAMURI \",    \"FullNameOtherLanguage\": \" \",    \"FirstName\": \"RAHUL\",    \"SecondName\": \"\",    \"LastName\": \"INJAMURI\",    \"SecondLastName\": \"\",    \"CompleteAddress\": \"BKASH CREDIT TO ALL PARTICIPATING MOBILE NUMBER\",    \"MobilePhone\": \"911234465745\",    \"DateOfBirth\": \"\",    \"IsIndividual\": true,    \"CountryIsoCode\": \"BD\",    \"CountryName\": \"BANGLADESH\",    \"StateName\": \"DHAKA\",    \"StateId\": \"BG046\",    \"CityName\": \"DHAKA\",    \"CityId\": 50274  },  \"TransactionInfo\": {    \"PaymentModeId\": \"G\",    \"PaymentModeName\": \"MOBILE CASH\",    \"ReceiveCurrencyIsoCode\": \"BDT\",    \"PurposeOfRemittanceId\": 1,    \"BankBranchId\": \"\",    \"PayerName\": \"BRAC BANK\",    \"PayerId\": \"BA10\",    \"PayingBranchId\": \"BA101158\",    \"PayingBranchName\": \"BRAC BANK - MOBILE CASH\",    \"SourceCurrencyName\": \"BHD\",    \"SourceCurrencyIsoCode\": \"BHD\",    \"Rate\": 207.0300,    \"TotalSentAmount\": 4.8255,    \"ServiceFee\": 1.0000,    \"HandlingAmount\": 0.0000,    \"FeeRate\": 0.0000,    \"FormOfPaymentId\": \"CA\",    \"FormOfPaymentName\": \"CASH\",    \"CashAmount\": 4.83,    \"Payout\": 792.0000,    \"CreditAmount\": 0.0000,    \"ProductId\": 0,    \"SentAmount\": 3.8255,    \"ReceiveAmount\": 792.0000,    \"SettlementRate\": 207.13,    \"CashierName\": \"WEB_BH0006\",    \"ProductName\": \"STANDARD\",    \"PayerBranchAdress\": \"BKASH CREDIT TO ALL PARTICIPATING MOBILE NUMBER\",    \"PayerBranchPhone1\": \"880-2-885 9202\",    \"PayerBranchPhone2\": \"\",    \"BackendFee\": 0.0000,    \"InvoiceStatusTimeStamps\": [      {        \"ReceiverId\": \"43923\",        \"Cashier\": \"WB043410BH\",        \"ChangeStatusDate\": \"2022-02-24T08:56:03.490-05:00\",        \"FlagId\": \"R\",        \"FlagName\": \"PENDING RELEASE\"      }    ],    \"BankRoutingNumber\": \"\",    \"ReferenceNumber\": \"BT45821407170075\",    \"SourceOfFundsId\": 9,    \"SourceOfFunds\": \"SALARY AND OVERTIME\"  },  \"Compliance\": {    \"IsPreAml\": false,    \"Accumulation\": 0.0,    \"SourceOfFundsRequired\": false,    \"IsSsnRequired\": false,    \"IsSecondIdRequired\": false  }}";
		ArrayList<String> reqData = new ArrayList<String>();
		
		reqData.add(res);
		
		Map<String,String> resultHM = readJSONRequestData(reqData);	
		System.out.println("resultHM :"+resultHM);
		
		System.out.println(resultHM.get("StatusName")+":"+resultHM.get("StatusId"));
	}
	
	public static void mymethod(String jsonData) throws JSONException
	{
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		
		String jsonVal = base64.decodeString(jsonData);
		jsonData = jsonVal.replaceAll("\\|", "\"");

		String jsonReturn = " ";
		String jsonValue = " ";

		if(!jsonData.equals(""))
		{
			org.json.JSONObject object = new org.json.JSONObject(jsonData);
			org.json.JSONArray errorArray = object.getJSONArray("errors");

			for(int i=0; i<errorArray.length(); i++)
			{
				org.json.JSONObject rec = errorArray.getJSONObject(i);
				
				String method = rec.getString("methodType");

				if(method.equals("method2"))
				{
					jsonReturn += "{\"textbox\":\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\",\"message\":\""+EnvProperties.getErrorMessage((rec.getString("msg") == null ? "" : rec.getString("msg")), Constants.language)+"\"},";
					
					jsonValue += "{\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\":\""+(rec.getString("textboxValue") == null ? "" : rec.getString("textboxValue"))+"\"},";
				}
				else if(method.equals("method4"))
				{
					jsonReturn += "{\"textbox\":\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\",\"message\":\""+EnvProperties.getErrorMessage((rec.getString("msg") == null ? "" : rec.getString("msg")), (rec.getString("paramName") == null ? "" : rec.getString("paramName")), EnvProperties.getFieldName((rec.getString("paramValue") == null ? "" : rec.getString("paramValue")), Constants.language), Constants.language)+"\"},";
					
					jsonValue += "{\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\":\""+(rec.getString("textboxValue") == null ? "" : rec.getString("textboxValue"))+"\"},";
				}
				else if(method.equals("method3"))
				{
					//String paramValuesArray = rec.getString("paramValues");
					org.json.JSONArray paramValuesA = rec.getJSONArray("paramValues");
					String paramValuesArray = paramValuesA.toString();

					Map<String, String> paramValuesMap = new HashMap<String, String>(); 	
					
					if(!paramValuesArray.equals(""))
					{ 
						String[] data = ((paramValuesArray.replace("{","").replace("}","").replace("[", "").replace("]", "").replace("\"", "")).replace("data:","")).split(",");

						for(int j=0; j<data.length; j++)
						{ 	
							String mapData = (String)data[j].trim(); //.replace("{","").replace("}","");
							paramValuesMap.put(mapData.split("~")[0], (String)(EnvProperties.getFieldName(mapData.split("~")[1], Constants.language))); 
						}

						jsonReturn += "{\"textbox\":\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\",\"message\":\""+EnvProperties.getErrorMessage((rec.getString("msg") == null ? "" : rec.getString("msg")), paramValuesMap, Constants.language)+"\"},";
						
						jsonValue += "{\""+(rec.getString("textbox") == null ? "" : rec.getString("textbox"))+"\":\""+(rec.getString("textboxValue") == null ? "" : rec.getString("textboxValue"))+"\"},";
					}	
				}
			}
			
			if(!((com.api.remitGuru.component.environment.Constants.enabledLogs).indexOf("ALL") != -1 || (com.api.remitGuru.component.environment.Constants.enabledLogs).indexOf("CONF") != -1))
				jsonValue = "CONFIDENTIAL ";

//			Logger.log("Client Validation error for ADMIN Login ID : " + (user_info.getLoginId() == null ? session.getId() : user_info.getLoginId()) + " \n Error : " + "{\"errors\":[ " + jsonReturn.substring(0,jsonReturn.length()-1) + " ]}"+ "\n \n{\"errorsValues\":[ " + jsonValue.substring(0,jsonValue.length()-1) + " ]}", "/secure/admin/geti18nJsonData.jsp", "SiteValidation", null, Logger.WARNING);	
			//Logger.log("Client Validation error for ADMIN Login ID : " +"" + " \n Error : " + "{\"errors\":[ " + jsonReturn.substring(0,jsonReturn.length()-1) + " ]}"+ "\n \n{\"errorsValues\":[ " + jsonValue.substring(0,jsonValue.length()-1) + " ]}", "/secure/admin/geti18nJsonData.jsp", "SiteValidation", null, Logger.WARNING);	
			
			System.out.println("{\"errors\":[ " + jsonReturn.substring(0,jsonReturn.length()-1) + " ]}");
		}
		else
		{
			System.out.println("{\"errors\":[  ]}");
		}
	}
	
	public static HashMap readJSONRequestData(ArrayList reqData)
	{
		HashMap requestDataHm	= new HashMap();

		JSONObject jsonPacket =null;

	 	try
	 	{
	 		jsonPacket = new JSONObject((String)reqData.get(0));
	 		 	
			if(jsonPacket != null)
			{		
				java.util.Iterator itr = jsonPacket.keys();
				
				while(itr.hasNext())
				{
					String tmpKey = (String)itr.next();
					String jPacket= (String) jsonPacket.get(tmpKey).toString();
							
					requestDataHm.put(tmpKey, jPacket.replaceAll("\\s+", " ").trim());
				}
			}			
		}
	 	catch(Exception e)
		{
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL, (String)reqData.get(4));
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
}
