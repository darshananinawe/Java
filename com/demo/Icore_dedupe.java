package com.demo;

import java.util.HashMap;

import com.api.remitGuru.component.util.XmlParser;

public class Icore_dedupe {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String res = "<?xml version='1.0' encoding='UTF-8'?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><ns0:executeServiceResponse xmlns:ns0=\"http://endpoint.fip.infosys.com\"><executeServiceReturn xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:type=\"xsd:string\"><FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n" + 
				"<Header>\r\n" + 
				"<ResponseHeader>\r\n" + 
				"<RequestMessageKey>\r\n" + 
				"<RequestUUID>a487a017-8f82-9983-a0a2-79686afa7e1f</RequestUUID>\r\n" + 
				"<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n" + 
				"<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + 
				"<ChannelId>ORP</ChannelId>\r\n" + 
				"</RequestMessageKey>\r\n" + 
				"<ResponseMessageInfo>\r\n" + 
				"<BankId>BR1</BankId>\r\n" + 
				"<TimeZone>GMT+05:30</TimeZone>\r\n" + 
				"<MessageDateTime>2022-08-11T20:09:39.473</MessageDateTime>\r\n" + 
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
				"<RespMsg>No Match Found</RespMsg></executeFinacleScript_CustomData>\r\n" + 
				"</executeFinacleScriptResponse></Body></FIXML></executeServiceReturn></ns0:executeServiceResponse></S:Body></S:Envelope>\r\n" + 
				"",groupId = "IUK";	
		
		String dedupeCheck = "", resStatus = "", emailCustId = "", mobileCustId = "" , custId1 = "", cifStatus1 = "", schemeCode1 = "", custId2 = "", cifStatus2 = "", schemeCode2 = "", custId3 = "", cifStatus3 = "",schemeCode3 = "",status = "F", respMsg = "";
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		if(null != res && !"".equals(res))
		{
			try 
			{
				parsedResponse = convertXMLToHashMap(res, groupId, "iCore_Dedupe_GB");
			} 
			catch (Throwable t) 
			{
				System.out.println("Error while parsing iCore_Dedupe response");
			}
		}
		
		System.out.println("parsedResponse iCore_Dedupe : " +parsedResponse  + " length :"+parsedResponse.size()  );
			
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			resStatus = parsedResponse.get("Status") == null ? ""  : parsedResponse.get("Status").trim();
			
				custId1 	= parsedResponse.get("CustId_1") == null ? ""  : parsedResponse.get("CustId_1").trim();
				cifStatus1 	= parsedResponse.get("CIF_status_1")== null ? ""  : parsedResponse.get("CIF_status_1").trim();
				schemeCode1 = parsedResponse.get("SchmCode_1")== null ? ""  : parsedResponse.get("SchmCode_1").trim();
				custId2 	= parsedResponse.get("CustId_2") == null ? ""  : parsedResponse.get("CustId_2").trim();
				cifStatus2 	= parsedResponse.get("CIF_status_2")== null ? ""  : parsedResponse.get("CIF_status_2").trim();
				schemeCode2 = parsedResponse.get("SchmCode_2")== null ? ""  : parsedResponse.get("SchmCode_2").trim();
				custId3 	= parsedResponse.get("CustId_3") == null ? ""  : parsedResponse.get("CustId_3").trim();
				cifStatus3 	= parsedResponse.get("CIF_status_3")== null ? ""  : parsedResponse.get("CIF_status_3").trim();
				schemeCode3 = parsedResponse.get("SchmCode_3")== null ? ""  : parsedResponse.get("SchmCode_3").trim();
				respMsg = parsedResponse.get("RespMsg")== null ? ""  : parsedResponse.get("RespMsg").trim();
			
		}
		
		System.out.println("resStatus :" + resStatus + " emailCustId :"+emailCustId  + " mobileCustId :"+mobileCustId  );
		

	}
	
	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	System.out.println("xmlMap : " + xmlMap.toString()  );
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		if("iCore_Dedupe_GB".equals(tagName))
        		{
        			HashMap<String,Object> fixml = null;
        			
        			fixml =  (HashMap<String,Object>)xmlMap.get("FIXML");
        			
        			System.out.println("fixml :"+fixml);
        			
        			System.out.println("tagName : " + tagName +  " actual Response  : " + xmlString   );

        			if(xmlMap.containsKey("S:Envelope"))
       		        {
                    	System.out.println("inside envolope xmlMap  : " + xmlMap   );

   	    				HashMap<String,Object> envEnvelope =  (HashMap<String,Object>)xmlMap.get("S:Envelope");
   	    				
                    	System.out.println(" envEnvelope  : " + envEnvelope   );
   	    				
   	    				HashMap<String,Object> envBody =  (HashMap<String,Object>)envEnvelope.get("S:Body");
   	    				
                    	System.out.println(" envBody  : " + envBody   );
   	    				
   	    				HashMap<String,Object> execureServiceResponse =  (HashMap<String,Object>)envBody.get("ns0:executeServiceResponse");
   	    				
                    	System.out.println(" execureServiceResponse  : " + execureServiceResponse   );
   	    				
   	    				//HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");
   	    				
                    	Object obj = execureServiceResponse.get("executeServiceReturn");
                    	
                    	if(null != obj && obj instanceof HashMap)
                    	{
       	    				HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");

                        	System.out.println(" executeServiceReturn  : " + executeServiceReturn   );

                        	if(executeServiceReturn.containsKey("<<value>>"))
                        	{
                            	System.out.println("xmlMap : " + executeServiceReturn.toString()  );
           	    				
           	    				fixml =  (HashMap<String,Object>)executeServiceReturn.get("<<value>>");
                        	}
                        	else
                        	{
                        		
                        		System.out.println("inside else ");
                        		fixml =  (HashMap<String,Object>)executeServiceReturn.get("FIXML");
                        	}
       	    				
       	    				System.out.println(" fixml  : " + fixml   );
                    	}
                    	else if(null != obj && obj instanceof String)
                    	{
                    		String executeServiceReturn =  (String)execureServiceResponse.get("executeServiceReturn");
       	    				
                        	System.out.println(" executeServiceReturn  : " + executeServiceReturn   );
                        	
                        	HashMap<String, Object> xmlMap1 = new XmlParser().parseXML(executeServiceReturn);
                        	
                        	System.out.println("xmlMap : " + xmlMap1.toString()  );
       	    				
       	    				fixml =  (HashMap<String,Object>)xmlMap1.get("FIXML");
       	    				 
       	    				System.out.println(" fixml  : " + fixml   );
                    	}
                    	
   	    		    }
       		        else
       		        {
       		        	
                    	System.out.println("outside envolope xmlMap  : " + xmlMap   );

       		        	fixml =  (HashMap<String,Object>)xmlMap.get("FIXML");
       		        	 
    	    			System.out.println(" fixml  : " + fixml   );

       		        }
        			
        			HashMap<String,Object> header =  (HashMap<String,Object>)fixml.get("Header");
            		
	    			System.out.println(" header  : " + header   );

            		HashMap<String,Object> resHeader =  (HashMap<String,Object>)header.get("ResponseHeader");
	    		
            		System.out.println(" resHeader  : " + resHeader   );

            		HashMap<String,Object> hostTxn =  (HashMap<String,Object>)resHeader.get("HostTransaction");
            		
            		System.out.println(" hostTxn  : " + hostTxn   );

            		String status  = (String)hostTxn.get("Status");
            		
            		respMap.put("Status", status);
            		
            		System.out.println(" status  : " + status   );

            		HashMap<String,Object> body =  (HashMap<String,Object>)fixml.get("Body");
            		
            		System.out.println(" body  : " + body   );

            		if("SUCCESS".equalsIgnoreCase(status))
            		{
            		
	            		HashMap<String,Object> executeFinacleRes =  (HashMap<String,Object>)body.get("executeFinacleScriptResponse");
	            		
	            		System.out.println(" executeFinacleRes  : " + executeFinacleRes   );
	            		
	            		HashMap<String,Object> executeFinacleCustomData =  (HashMap<String,Object>)executeFinacleRes.get("executeFinacleScript_CustomData");
	            		
	            		System.out.println(" executeFinacleCustomData  : " + executeFinacleCustomData   );
	
	            		String custId_Id1 = executeFinacleCustomData.get("CustId_1") == null ? "" : (String)executeFinacleCustomData.get("CustId_1");
	            		String cifStatusId1 = executeFinacleCustomData.get("CIF_status_1") == null ? "" : (String)executeFinacleCustomData.get("CIF_status_1");
	            		String schemeCode1 = executeFinacleCustomData.get("SchmCode_1") == null ? "" : (String)executeFinacleCustomData.get("SchmCode_1");
	            		String custId_Id2 = executeFinacleCustomData.get("CustId_2") == null ? "" : (String)executeFinacleCustomData.get("CustId_2");
	            		String cifStatusId2 = executeFinacleCustomData.get("CIF_status_2") == null ? "" : (String)executeFinacleCustomData.get("CIF_status_2");
	            		String schemeCode2 = executeFinacleCustomData.get("SchmCode_2") == null ? "" : (String)executeFinacleCustomData.get("SchmCode_2");
	            		String custId_Id3 = executeFinacleCustomData.get("CustId_3") == null ? "" : (String)executeFinacleCustomData.get("CustId_3");
	            		String cifStatusId3 = executeFinacleCustomData.get("CIF_status_3") == null ? "" : (String)executeFinacleCustomData.get("CIF_status_3");
	            		String schemeCode3 = executeFinacleCustomData.get("SchmCode_3") == null ? "" : (String)executeFinacleCustomData.get("SchmCode_3");
	            		
	            		String respMsg = executeFinacleCustomData.get("RespMsg") == null ? "" : (String)executeFinacleCustomData.get("RespMsg");
	            		
	            		System.out.println(" respMsg  : " + respMsg   );
	
	            		
	            		respMap.put("RespMsg", respMsg);
	            		respMap.put("CustId_1", custId_Id1);	
	            		respMap.put("CIF_status_1", cifStatusId1);	
	            		respMap.put("SchmCode_1", schemeCode1);	
	            		respMap.put("CustId_2", custId_Id2);	
	            		respMap.put("CIF_status_2", cifStatusId2);	
	            		respMap.put("SchmCode_2", schemeCode2);	
	            		respMap.put("CustId_3", custId_Id3);	
	            		respMap.put("CIF_status_3", cifStatusId3);	
	            		respMap.put("SchmCode_3", schemeCode3);
            		}
            		else
            		{
            			HashMap<String,Object> Error =  (HashMap<String,Object>)body.get("Error");
	            		
	            		System.out.println(" Error  : " + Error );
	            		
	            		HashMap<String,Object> FIBusinessException =  (HashMap<String,Object>)Error.get("FIBusinessException");
	            		
	            		HashMap<String,Object> ErrorDetail =  (HashMap<String,Object>)FIBusinessException.get("ErrorDetail");
	            		
	            		String errorDesc = (String)ErrorDetail.get("ErrorDesc");
	            		
	            		respMap.put("Error", Error.toString());
	            		
	            		respMap.put("ErrorDesc", errorDesc);
            		}
        		}
        	}
        }
        catch(Throwable t)
		{
			System.out.println("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":" );
		}

        return respMap;
    }

}
