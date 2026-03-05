package com.demo;

import java.util.HashMap;

import com.api.remitGuru.component.util.XmlParser;

public class IcoreCIffParse {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String res = "<env:Envelope xmlns:env=\"http://schemas.xmlsoap.org/soap/envelope/\"><env:Header/><env:Body><m:executeServiceResponse xmlns:m=\"http://webservice.fiusb.ci.infosys.com\"><executeServiceReturn><FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n" + 
				"<Header>\r\n" + 
				"<ResponseHeader>\r\n" + 
				"<RequestMessageKey>\r\n" + 
				"<RequestUUID>1b5402b7-0790-4ac7-a200-a7e0329ecd69</RequestUUID>\r\n" + 
				"<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n" + 
				"<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + 
				"<ChannelId>ORP</ChannelId>\r\n" + 
				"</RequestMessageKey>\r\n" + 
				"<ResponseMessageInfo>\r\n" + 
				"<BankId>BQ8</BankId>\r\n" + 
				"<TimeZone></TimeZone>\r\n" + 
				"<MessageDateTime>2023-07-02T18:50:18.863</MessageDateTime>\r\n" + 
				"</ResponseMessageInfo><UBUSTransaction>\r\n" + 
				"<Id/>\r\n" + 
				"<Status/>\r\n" + 
				"</UBUSTransaction>\r\n" + 
				"<HostTransaction>\r\n" + 
				"<Id/>\r\n" + 
				"<Status>SUCCESS</Status>\r\n" + 
				"</HostTransaction>\r\n" + 
				"<HostParentTransaction>\r\n" + 
				"<Id/>\r\n" + 
				"<Status/>\r\n" + 
				"</HostParentTransaction>\r\n" + 
				"<CustomInfo/>\r\n" + 
				"</ResponseHeader>\r\n" + 
				"</Header>\r\n" + 
				"<Body>\r\n" + 
				"<executeFinacleScriptResponse>\r\n" + 
				"<ExecuteFinacleScriptOutputVO>\r\n" + 
				"</ExecuteFinacleScriptOutputVO><executeFinacleScript_CustomData>\r\n" + 
				"<Success>N</Success><ErrorDesc>CIF Modification Failed - Current Address is required, please provide the value</ErrorDesc></executeFinacleScript_CustomData>\r\n" + 
				"</executeFinacleScriptResponse></Body></FIXML></executeServiceReturn></m:executeServiceResponse></env:Body></env:Envelope>";

		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		String apiStatus = "",successFlag = "", sucMsg = "", status = "F", errDesc = "";
		
		if(null != res && !"".equals(res))
		{
			try 
			{
				parsedResponse = convertXMLToHashMap(res, "ICA", "iCore_CIFCreation");
			} 
			catch (Throwable t) 
			{
				t.printStackTrace();
				//Logger.log("Error while parsing  response", "API_Integrations.java", "iCoreCIF_Integrations", t, Logger.CRITICAL, groupId);
			}
		}
		
		System.out.println("parsedResponse iCore_CIFCreation : " +parsedResponse  + " length :"+parsedResponse.size());
		
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			apiStatus = parsedResponse.get("Status") == null ? ""  : parsedResponse.get("Status").trim();
			successFlag = parsedResponse.get("Success") == null ? ""  : parsedResponse.get("Success").trim();
			sucMsg = parsedResponse.get("SUCCESS_MSG")== null ? ""  : parsedResponse.get("SUCCESS_MSG").trim();
			errDesc = parsedResponse.get("ErrorDesc")== null ? ""  : parsedResponse.get("ErrorDesc").trim();
		}
		
		System.out.println("apiStatus :" + apiStatus + " sucMsg :"+ sucMsg +"successFlag :"+successFlag+": errDesc :"+errDesc);
		
	
	}

	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	
        	//System.out.println("tagName : " + tagName +  " actual Response  : " + xmlString );
        	
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	//System.out.println("xmlMap : " + xmlMap);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
				if("iCore_CIFCreation".equals(tagName))
				{
					HashMap<String,Object> envEnvelope =  (HashMap<String,Object>)xmlMap.get("env:Envelope");
						
			    	HashMap<String,Object> envBody =  (HashMap<String,Object>)envEnvelope.get("env:Body");
							
					HashMap<String,Object> execureServiceResponse =  (HashMap<String,Object>)envBody.get("m:executeServiceResponse");
					
					//HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");
					
					HashMap<String,Object> fiXML = null;
					
					Object obj = execureServiceResponse.get("executeServiceReturn");
			    	
			    	if(null != obj && obj instanceof HashMap)
			    	{
							HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");
			
							//System.out.println(" executeServiceReturn  : " + executeServiceReturn);
			
			        	fiXML =  (HashMap<String,Object>)executeServiceReturn.get("FIXML");
							
			        	//System.out.println(" fiXML  : " + fiXML );
			    	}
			    	else if(null != obj && obj instanceof String)
			    	{
			    		String executeServiceReturn =  (String)execureServiceResponse.get("executeServiceReturn");
							
			    		//System.out.println(" executeServiceReturn  : " + executeServiceReturn);
			        	
			        	HashMap<String, Object> xmlMap1 = new XmlParser().parseXML(executeServiceReturn);
			        	
			        	//System.out.println("xmlMap : " + xmlMap1.toString() );
							
			        	fiXML =  (HashMap<String,Object>)xmlMap1.get("FIXML");
							 
			        	//System.out.println(" fiXML  : " + fiXML );
			    	}
			    	
					//HashMap<String,Object> fiXML =  (HashMap<String,Object>)executeServiceReturn.get("FIXML");
					
					HashMap<String,Object> body =  (HashMap<String,Object>)fiXML.get("Body");
					
					HashMap<String,Object> executeFinacleRes =  (HashMap<String,Object>)body.get("executeFinacleScriptResponse");
					
					HashMap<String,Object> executeFinacleCustomData =  (HashMap<String,Object>)executeFinacleRes.get("executeFinacleScript_CustomData");
			
					String Status  		= (String)executeFinacleCustomData.get("Status");
					String Success 		= (String)executeFinacleCustomData.get("Success");
					String sucMsg		= (String)executeFinacleCustomData.get("SUCCESS_MSG");
					String errorDesc	= (String)executeFinacleCustomData.get("ErrorDesc");
				
					respMap.put("Status", Status);	
					respMap.put("Success", Success);	
					respMap.put("SUCCESS_MSG", sucMsg);	
					respMap.put("ErrorDesc", errorDesc);	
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
