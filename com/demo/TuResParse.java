package com.demo;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.XmlParser;

public class TuResParse {

	public static void main(String[] args) {
		
		ArrayList<String> respResult = new ArrayList<String>();
		// TODO Auto-generated method stub
		String res = "{\"Authentication\":{\"Status\":\"PasswordHasExpired\",\"Token\":\"e958a06a-5b86-40fa-bc0d-f166fc2f293f\"},\"ContextData\":[{\"Key\":\"AlertsRisk\",\"Value\":\"Low\"},{\"Key\":\"AlertsScore\",\"Value\":\"0\"},{\"Key\":\"Decision\",\"Value\":\"Lockout\"},{\"Key\":\"EBVSIDRemarks\",\"Value\":\"<object>\\r\\n<UniqueID>000019182262</UniqueID>\\r\\n<AMLBureau>Y</AMLBureau>\\r\\n<AMLDirserv>\\r\\n</AMLDirserv>\\r\\n<BureauHit>Y</BureauHit>\\r\\n<FraudFlag>N</FraudFlag>\\r\\n<LastName>Y</LastName>\\r\\n<FirstName>Y</FirstName>\\r\\n<MiddleName>X</MiddleName>\\r\\n<Civic>Y</Civic>\\r\\n<Street>Y</Street>\\r\\n<Apt>Y</Apt>\\r\\n<City>Y</City>\\r\\n<Prov>Y</Prov>\\r\\n<Postal>Y</Postal>\\r\\n<Telephone>M</Telephone>\\r\\n<DOB>Y</DOB>\\r\\n<SIN>Y</SIN>\\r\\n<AMLLastName>\\r\\n</AMLLastName>\\r\\n<AMLFirstName>TEHAL           </AMLFirstName>\\r\\n<AMLMiddleName>SINGH     </AMLMiddleName>\\r\\n<AMLCity>\\r\\n</AMLCity>\\r\\n</object>\\r\\n\"},{\"Key\":\"EBVSIDResult\",\"Value\":\"Pass\"},{\"Key\":\"EBVSRemarks\",\"Value\":\"\"},{\"Key\":\"EBVSResult\",\"Value\":\"\"},{\"Key\":\"EDIRSMatch\",\"Value\":\"\"},{\"Key\":\"EDIRSRemarks\",\"Value\":\"\"},{\"Key\":\"ErrorCode\",\"Value\":\"\"},{\"Key\":\"ErrorMessage\",\"Value\":\"\"},{\"Key\":\"ExternalApplicationId\",\"Value\":\"193db6b5473c440bb4298a8e5855f40d\"},{\"Key\":\"HRFAAlertCode\",\"Value\":\"<HRFAAlertCodes></HRFAAlertCodes>\"},{\"Key\":\"IDMismatchAlertCode\",\"Value\":\"\"},{\"Key\":\"OtherAlertCode\",\"Value\":\"\"},{\"Key\":\"TEResponse\",\"Value\":\"\"},{\"Key\":\"ApplicationId\",\"Value\":\"16259419\"}],\"ErrorInfo\":null,\"ExceptionInfo\":null,\"ResponseInfo\":{\"ApplicationId\":16259419,\"CurrentQueue\":null,\"SolutionSetInstanceId\":\"fb3fc865-bda4-4ce8-a4ff-135d57cb28fc\"},\"Status\":\"Success\"}";
		
		String tuReferenceId = "", eBVS = "", HRFA = "",dtdCode ="", HRFACode = "",  Category = "", IDMatch = "",IDMATCHCode = "", AuthQuestion = "",amlBureau = "";
		
		
		Map<String, String> resultHM = new HashMap<String, String>();
		
		if(null != res && !"".equals(res))
		{
			try 
			{
				resultHM = parseTUResponse(res, "ICA");
			} 
			catch (Exception e) 
			{
				e.printStackTrace();
				//Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "API_Integrations.java", "TU_Integrations", null, Logger.INFO,remitAPIReqDto.getGroupId());	
			}
			
			System.out.println("resultHM :"+resultHM);
			if(null != resultHM && resultHM.size() > 0)
			{
				 eBVS = resultHM.get("EBVSIDResult") == null ? "Fail" :  resultHM.get("EBVSIDResult");
				 HRFA= "Pass";
				 IDMatch = "Pass";
				
				HashMap<String, String> newMap = new HashMap<>();
				
				if(null != resultHM.get("HRFAAlertCode") && !"".equals(resultHM.get("HRFAAlertCode")))
				{
					newMap = new HashMap<>();
					try 
					{
						newMap = convertXMLToHashMap(resultHM.get("HRFAAlertCode") , "ICA", "HRFAAlertCodes");
					} 
					catch (Exception e) 
					{
						e.printStackTrace();
						//Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "API_Integrations.java", "TU_Integrations", null, Logger.INFO,remitAPIReqDto.getGroupId());	
					}
					resultHM.putAll(newMap);
					
					if(null != resultHM.get("Alertcode"))
					{
						HRFACode = resultHM.get("Alertcode");
					}
					
					if(!"".equals(HRFACode))
					{
						HRFA = "Fail";
					}
					else
					{
						HRFA = "Pass";
					}
					
					if(null != resultHM.get("DTDCode"))
					{
						dtdCode = resultHM.get("DTDCode");
					}
				}
				
				if(null != resultHM.get("IDMismatchAlertCode") && !"".equals(resultHM.get("IDMismatchAlertCode")))
				{
					newMap = new HashMap<>();
					try 
					{
						newMap = convertXMLToHashMap(resultHM.get("IDMismatchAlertCode") , "ICA", "IDMismatchAlertCodes");
					} 
					catch (Exception e) 
					{
						e.printStackTrace();
						//Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "API_Integrations.java", "TU_Integrations", null, Logger.INFO,remitAPIReqDto.getGroupId());	
					}
					resultHM.putAll(newMap);
					
					if(null != resultHM.get("Alertcode"))
					{
						IDMATCHCode = resultHM.get("Alertcode");
					}
					
					if(!"".equals(HRFACode))
					{
						IDMatch = "Fail";
					}
					else
					{
						IDMatch = "Pass";
					}
				}
				
				if(null != resultHM.get("EBVSIDRemarks") && !"".equals(resultHM.get("EBVSIDRemarks")))
				{
					newMap = new HashMap<>();
					try 
					{
						newMap = convertXMLToHashMap(resultHM.get("EBVSIDRemarks") ,"ICA", "object");
					} 
					catch (Exception e) 
					{
						e.printStackTrace();
						//Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "API_Integrations.java", "TU_Integrations", null, Logger.INFO,remitAPIReqDto.getGroupId());	
					}
					resultHM.putAll(newMap);
					
					if(null != resultHM.get("AMLBureau"))
					{
						amlBureau = resultHM.get("AMLBureau");
					}
					
					if(",Y,R,".contains("," + amlBureau + ","))
					{
						eBVS = "Pass";
					}
					else
					{
						eBVS = "fail";
					}
				}
			}
		}
		
		respResult.add("");
		respResult.add(tuReferenceId);
		respResult.add(eBVS);
		respResult.add(HRFA);
		respResult.add(HRFACode);
		respResult.add(resultHM.get("Category") == null ? "" :  resultHM.get("Category"));
		respResult.add(IDMatch);
		respResult.add(resultHM.get("Decision") == null ? "" :  resultHM.get("Decision"));	
		respResult.add(resultHM.get("ExamDetails") == null ? "" :  resultHM.get("ExamDetails"));	
		respResult.add("");
		respResult.add(resultHM.get("ApplicationId") == null ? "" :  resultHM.get("ApplicationId"));
		respResult.add(resultHM.get("Status") == null ? "" :  resultHM.get("Status"));
		respResult.add(dtdCode);
		respResult.add(amlBureau);
		respResult.add(resultHM.get("UniqueID")  == null ? "" :  resultHM.get("UniqueID"));
		respResult.add(resultHM.get("01Type")  == null ? "" :  resultHM.get("01Type"));
		respResult.add(resultHM.get("01SourceName")  == null ? "" :  resultHM.get("01SourceName"));
		respResult.add(resultHM.get("01AccountNumber")  == null ? "" :  resultHM.get("01AccountNumber"));
		respResult.add(resultHM.get("02Type")  == null ? "" :  resultHM.get("02Type"));
		respResult.add(resultHM.get("02SourceName")  == null ? "" :  resultHM.get("02SourceName"));
		respResult.add(resultHM.get("02AccountNumber")  == null ? "" :  resultHM.get("02AccountNumber"));
		
		String  uniqueId = "", type01 = "", sourceName01 ="", accNo01 = "", type02 = "", sourceName02 ="", accNo02 = ""
				, examData = "", tuId = "", applicationId ="", tuStatus = "";
		
		if(respResult != null && respResult.size() > 0)
		{
			tuReferenceId= (String)respResult.get(1);
			eBVS 		= (String)respResult.get(2);
			HRFA 		= (String)respResult.get(3);
			HRFACode 	= (String)respResult.get(4);
			Category 	= (String)respResult.get(5);
			IDMatch 	= (String)respResult.get(6);
			AuthQuestion= (String)respResult.get(7);
			examData	= (String)respResult.get(8);
			tuId 		= (String)respResult.get(9);
			applicationId = (String)respResult.get(10);
			tuStatus 	  = (String)respResult.get(11);
			dtdCode 	  = (String)respResult.get(12);
			amlBureau 	  = (String)respResult.get(13);
			uniqueId 	  = (String)respResult.get(14);
			type01 	  	  = (String)respResult.get(15);
			sourceName01  = (String)respResult.get(16);
			accNo01 	  = (String)respResult.get(17);
			type02 	  	  = (String)respResult.get(18);
			sourceName02  = (String)respResult.get(19);
			accNo02	  	  = (String)respResult.get(20);
			
			System.out.println("tuStatus :"+tuStatus+": amlBureau :"+amlBureau);
			
			String priIdDocCode = "", priIdNo = "", priIdIssueCountry = "", priIdIssueDate = "", priIdExpDate = "", secIdDocCode = "", secIdNo = "", secIdIssueCountry = "", secIdIssueDate = "", secIdExpDate = "";
			
			if("Y".equals(amlBureau))
			{
				priIdDocCode = "P0042R";
				priIdNo = uniqueId;
				priIdIssueCountry = "TU CANADA";
				priIdIssueDate = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
				priIdExpDate = "2099-12-31";
				secIdDocCode = "";
				secIdNo = "";
				secIdIssueCountry = "";
				secIdIssueDate =  null;
				secIdExpDate = null;
			}
			else if("R".equals(amlBureau))
			{
				priIdDocCode = "P055R";
				priIdNo = accNo01.trim();

				if(sourceName01.length() > 30)
					sourceName01 = sourceName01.substring(0, 31);
				
				priIdIssueCountry = (sourceName01+" ,CANADA");
				 
				if(priIdIssueCountry.length() > 39)
					priIdIssueCountry = priIdIssueCountry.substring(0, 40);
				
				priIdIssueDate = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
				priIdExpDate = "2099-12-31";
				secIdDocCode = "S059R";
				secIdNo = accNo02;
				
				if(sourceName02.length() > 30)
					sourceName02 = sourceName02.substring(0, 31);
				
				secIdIssueCountry = (sourceName02+" ,CANADA");
				 
				if(secIdIssueCountry.length() > 39)
					secIdIssueCountry = secIdIssueCountry.substring(0, 40);
				
				secIdIssueDate = RGUtil.getFomattedDate("yyyy-MM-dd", new Date());
				secIdExpDate = "2099-12-31";
			}
		
			int updDocResult = -1;
			
			ArrayList usrData = new ArrayList();
			
			usrData.add("ICA");
			usrData.add("123456789");
			usrData.add(priIdDocCode);
			usrData.add(priIdNo);
			usrData.add(priIdIssueDate);
			usrData.add(priIdExpDate);
			usrData.add(priIdIssueCountry);
			usrData.add(secIdDocCode);
			usrData.add(secIdNo);
			usrData.add(secIdIssueDate);
			usrData.add(secIdExpDate);
			usrData.add(secIdIssueCountry);
			usrData.add("");
			usrData.add("");
			usrData.add("");
			usrData.add("");
			usrData.add("");
			
			System.out.println("usrData"+usrData);
		}
	}

	private static Map<String, String> parseTUResponse(String jsonString ,String groupId)
	{
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(jsonString);
		Map<String,String> responseHm = trjsonp.readJSONRequestData(reqData);	
		
		if(null != responseHm && responseHm.size() > 0)
		{
			String contextData = responseHm.get("ContextData");
			
			//Logger.log("contextData : "+contextData , "API_Integrations.java", "TU_Integrations",null, Logger.INFO,groupId);	

			if(null != contextData)
			{
				try 
				{
					JSONArray ary = new JSONArray(contextData);
					
					for (int i = 0; i < ary.length(); i++) 
					{
					    JSONObject jsonobject = ary.getJSONObject(i);
					    String key = jsonobject.getString("Key");
					    String value = jsonobject.getString("Value");
					    responseHm.put(key, value);
					}
				} 
				catch (JSONException t) 
				{
					//Logger.log("Error while calling parseTUResponse", "API_Integrations.java", "TU_Integrations", t, Logger.CRITICAL, groupId);
				}
			}
		}
		
		if(null != responseHm.get("ResponseInfo") && !"".equals(responseHm.get("ResponseInfo")))
		{
			reqData = new ArrayList<String>();
			reqData.add(responseHm.get("ResponseInfo"));
			Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
			responseHm.putAll(responseHmNew);
		}
		
		return responseHm;
	}
	
	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	
        	//Logger.log("tagName : " + tagName +  " actual Response  : " + xmlString  , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	//Logger.log("xmlMap : " + xmlMap , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		 if("object".equals(tagName))
         		{
     				HashMap<String,Object> xml =  (HashMap<String,Object>)xmlMap.get("object");
     				
     				String AMLBureau = (String)xml.get("AMLBureau");
 					
 					respMap.put("AMLBureau", AMLBureau);
 					
 					String UniqueID = (String)xml.get("UniqueID");
 					
 					respMap.put("UniqueID", UniqueID);
     				
 					HashMap<String,Object> RecordKepping = new HashMap<String,Object>();
 					HashMap<String,Object> item1 = new HashMap<String,Object>(); 
 					HashMap<String,Object> item0 = new HashMap<String,Object>(); 
 					
 					if(xml.containsKey("RecordKepping"))
 					{
 						RecordKepping =   (HashMap<String,Object>)xml.get("RecordKepping");
 					}
 					
 					if(null !=  RecordKepping)
 					{
 						if(RecordKepping.containsKey("item1"))
 						{
 							item1 =  (HashMap<String,Object>)RecordKepping.get("item1");
 						}
 						
 						if(RecordKepping.containsKey("item0"))
 						{
 							 item0 =  (HashMap<String,Object>)RecordKepping.get("item0");
 						}
 					}
 					
 					respMap.put("01SourceName", item1.get("SourceName") == null ? "" : (String)item1.get("SourceName"));
 					respMap.put("01AccountNumber", item1.get("AccountNumber") == null ? "" : (String)item1.get("AccountNumber"));
 					respMap.put("01Type", item1.get("Type") == null ? "" : (String)item1.get("Type"));
 					
 					respMap.put("02SourceName",item0.get("SourceName") == null ? "" : (String)item0.get("SourceName"));
 					respMap.put("02AccountNumber", item0.get("AccountNumber") == null ? "" : (String)item0.get("AccountNumber"));
 					respMap.put("02Type", item0.get("Type") == null ? "" : (String)item0.get("Type"));
        	}
        		 else if("HRFAAlertCodes".equals(tagName))
         		{
         			HashMap<String,Object> ss =  (HashMap<String,Object>)xmlMap.get(tagName);
         			
         			System.out.println("ss :"+ss);
         			
         			HashMap<String,Object> ss1 =  (HashMap<String,Object>)xmlMap.get("HRFAAlertCode");
         			
         			System.out.println("ss :"+ss);
         			System.out.println("ss1 :"+ss1);
 	        		
         			//HashMap<String,Object> ss2 =  (HashMap<String,Object>)ss1.get(tagName);
         			if(null != ss1)
             		{
         				for(Map.Entry<String,Object> m: ss1.entrySet())
     	        		{
     	        			respMap.put(m.getKey(), (String)m.getValue());
     	        		} 
             		}
             		
         		}
        		 else
         		{
         			//Logger.log("Else tagName : " + tagName, "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

 	        		HashMap<String,Object> ss =  (HashMap<String,Object>)xmlMap.get(tagName);
 	        		
 	        		for(Map.Entry<String,Object> m: ss.entrySet())
 	        		{
 	        			respMap.put(m.getKey(), (String)m.getValue());
 	        		}
 	        	}
         	}
         }
         catch(Throwable t)
 		{
        	 t.printStackTrace();
 			//Logger.log("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
 		}

         return respMap;
     }
        		

}
