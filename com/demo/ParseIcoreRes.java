package com.demo;

import java.util.HashMap;

import com.api.remitGuru.component.util.XmlParser;

public class ParseIcoreRes {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String res = "<?xml version='1.0' encoding='UTF-8'?>\r\n" + 
				"<S:Envelope\r\n" + 
				"	xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\">\r\n" + 
				"	<S:Body>\r\n" + 
				"		<ns0:executeServiceResponse\r\n" + 
				"			xmlns:ns0=\"http://endpoint.fip.infosys.com\">\r\n" + 
				"			<executeServiceReturn\r\n" + 
				"				xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\"\r\n" + 
				"				xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:type=\"xsd:string\">\r\n" + 
				"				<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\"\r\n" + 
				"					xmlns=\"http://www.finacle.com/fixml\"\r\n" + 
				"					xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n" + 
				"					<Header>\r\n" + 
				"						<ResponseHeader>\r\n" + 
				"							<RequestMessageKey>\r\n" + 
				"								<RequestUUID>e65618cc-d0d3-9a08-9b18-1bb9d6b160e8</RequestUUID>\r\n" + 
				"								<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n" + 
				"								<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + 
				"								<ChannelId>ORP</ChannelId>\r\n" + 
				"							</RequestMessageKey>\r\n" + 
				"							<ResponseMessageInfo>\r\n" + 
				"								<BankId>BR1</BankId>\r\n" + 
				"								<TimeZone>GMT+05:30</TimeZone>\r\n" + 
				"								<MessageDateTime>2022-05-18T16:41:31.718</MessageDateTime>\r\n" + 
				"							</ResponseMessageInfo>\r\n" + 
				"							<UBUSTransaction>\r\n" + 
				"								<Id/>\r\n" + 
				"								<Status/>\r\n" + 
				"							</UBUSTransaction>\r\n" + 
				"							<HostTransaction>\r\n" + 
				"								<Id/>\r\n" + 
				"								<Status>SUCCESS</Status>\r\n" + 
				"							</HostTransaction>\r\n" + 
				"							<HostParentTransaction>\r\n" + 
				"								<Id/>\r\n" + 
				"								<Status/>\r\n" + 
				"							</HostParentTransaction>\r\n" + 
				"							<CustomInfo/>\r\n" + 
				"						</ResponseHeader>\r\n" + 
				"					</Header>\r\n" + 
				"					<Body>\r\n" + 
				"						<executeFinacleScriptResponse>\r\n" + 
				"							<ExecuteFinacleScriptOutputVO></ExecuteFinacleScriptOutputVO>\r\n" + 
				"							<executeFinacleScript_CustomData>\r\n" + 
				"								<RespMsg>No Match Found</RespMsg>\r\n" + 
				"							</executeFinacleScript_CustomData>\r\n" + 
				"						</executeFinacleScriptResponse>\r\n" + 
				"					</Body>\r\n" + 
				"				</FIXML>\r\n" + 
				"			</executeServiceReturn>\r\n" + 
				"		</ns0:executeServiceResponse>\r\n" + 
				"	</S:Body>\r\n" + 
				"</S:Envelope>";
		
		res = "<?xml version='1.0' encoding='UTF-8'?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><ns0:executeServiceResponse xmlns:ns0=\"http://endpoint.fip.infosys.com\"><executeServiceReturn xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:type=\"xsd:string\"><FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
				+ "<Header>\r\n"
				+ "<ResponseHeader>\r\n"
				+ "<RequestMessageKey>\r\n"
				+ "<RequestUUID>c159db02-9f71-4d9a-a6ae-cd9da8e0181a</RequestUUID>\r\n"
				+ "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
				+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n"
				+ "<ChannelId>ORP</ChannelId>\r\n"
				+ "</RequestMessageKey>\r\n"
				+ "<ResponseMessageInfo>\r\n"
				+ "<BankId>BQ8</BankId>\r\n"
				+ "<TimeZone>GMT+05:30</TimeZone>\r\n"
				+ "<MessageDateTime>2025-08-28T12:33:49.307</MessageDateTime>\r\n"
				+ "</ResponseMessageInfo><UBUSTransaction>\r\n"
				+ "<Id/>\r\n"
				+ "<Status/>\r\n"
				+ "</UBUSTransaction>\r\n"
				+ "<HostTransaction>\r\n"
				+ "<Id/>\r\n"
				+ "<Status>SUCCESS</Status>\r\n"
				+ "</HostTransaction>\r\n"
				+ "<HostParentTransaction>\r\n"
				+ "<Id/>\r\n"
				+ "<Status/>\r\n"
				+ "</HostParentTransaction>\r\n"
				+ "<CustomInfo/>\r\n"
				+ "</ResponseHeader>\r\n"
				+ "</Header>\r\n"
				+ "<Body>\r\n"
				+ "<executeFinacleScriptResponse>\r\n"
				+ "<ExecuteFinacleScriptOutputVO>\r\n"
				+ "</ExecuteFinacleScriptOutputVO><executeFinacleScript_CustomData>\r\n"
				+ "<Mobile>0009538775501080</Mobile><Email>IIe@t2d.URX</Email><HomePh>0009536346316342</HomePh><address1>XXXXXX</address1><address2></address2><city>C4361</city><state>ON</state><cntry>CA</cntry><pin>M3C 1A6</pin><commaddress1></commaddress1><commaddress2></commaddress2><commcity></commcity><commstate></commstate><commcntry></commcntry><commpin></commpin></executeFinacleScript_CustomData>\r\n"
				+ "</executeFinacleScriptResponse></Body></FIXML></executeServiceReturn></ns0:executeServiceResponse></S:Body></S:Envelope>";
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		
		if(null != res && !"".equals(res))
		{
			try 
			{
				//parsedResponse = convertXMLToHashMap(res, "IUK","iCore_Dedupe_GB");
				parsedResponse = convertXMLToHashMap(res, "IUK","iCore_Kyc_Inquiry");
			} 
			catch (Throwable t) 
			{
				t.printStackTrace();
				//Logger.log("Error while parsing iCore_Dedupe response", "API_Integrations.java", "iCoreDedupe_Integrations", t, Logger.CRITICAL, groupId);
			}
		}
		
		System.out.println("parsedResponse :"+parsedResponse);

	}
	
	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	
        	System.out.println("tagName : " + tagName +  " actual Response  : " + xmlString );

        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	System.out.println("xmlMap : " + xmlMap.toString());
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		//need new method to add data in map as per below pattern(ContextData~EBVSIDResult) to get final result in single map
        		//HashMap<String,String> formulatedMap = new XmlParser().getFormulatedMap(xmlMap, groupId);
        		
        		//need to set all params from doc and set
        		//respMap.put("EBVSIDResult", formulatedMap.get("ContextData~EBVSIDResult"));
        		
        		//respMap.put("EBVSIDResult", "Pass");
        		
        		//respMap = xmlMap.get("ContextData");
        		
        		
        			if("iCore_Dedupe_GB".equals(tagName))
            		{
            			HashMap<String,Object> fixml = null;
            			
                    	System.out.println("tagName : " + tagName +  " actual Response  : " + xmlString );

            			if(xmlMap.containsKey("S:Envelope"))
           		        {
                        	System.out.println("inside envolope xmlMap  : " + xmlMap );

       	    				HashMap<String,Object> envEnvelope =  (HashMap<String,Object>)xmlMap.get("S:Envelope");
       	    				
                        	System.out.println(" envEnvelope  : " + envEnvelope );
       	    				
       	    				HashMap<String,Object> envBody =  (HashMap<String,Object>)envEnvelope.get("S:Body");
       	    				
                        	System.out.println(" envBody  : " + envBody );
       	    				
       	    				HashMap<String,Object> execureServiceResponse =  (HashMap<String,Object>)envBody.get("ns0:executeServiceResponse");
       	    				
                        	System.out.println(" execureServiceResponse  : " + execureServiceResponse );
       	    				
       	    				//HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");
       	    				
                        	Object obj = execureServiceResponse.get("executeServiceReturn");
                        	
                        	if(null != obj && obj instanceof HashMap)
                        	{
           	    				HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");

                            	System.out.println(" executeServiceReturn  : " + executeServiceReturn );

           	    				fixml =  (HashMap<String,Object>)executeServiceReturn.get("FIXML");
           	    				
           	    				System.out.println(" fixml  : " + fixml );
                        	}
                        	else if(null != obj && obj instanceof String)
                        	{
                        		String executeServiceReturn =  (String)execureServiceResponse.get("executeServiceReturn");
           	    				
                            	System.out.println(" executeServiceReturn  : " + executeServiceReturn );
                            	
                            	HashMap<String, Object> xmlMap1 = new XmlParser().parseXML(executeServiceReturn);
                            	
                            	System.out.println("xmlMap : " + xmlMap1.toString());
           	    				
           	    				fixml =  (HashMap<String,Object>)xmlMap1.get("FIXML");
           	    				 
           	    				System.out.println(" fixml  : " + fixml );
                        	}
                        	
       	    		    }
           		        else
           		        {
           		        	
                        	System.out.println("outside envolope xmlMap  : " + xmlMap );

           		        	fixml =  (HashMap<String,Object>)xmlMap.get("FIXML");
           		        	 
        	    			System.out.println(" fixml  : " + fixml );

           		        }
            			
            			HashMap<String,Object> header =  (HashMap<String,Object>)fixml.get("Header");
                		
    	    			System.out.println(" header  : " + header );

                		HashMap<String,Object> resHeader =  (HashMap<String,Object>)header.get("ResponseHeader");
    	    		
                		System.out.println(" resHeader  : " + resHeader );

                		HashMap<String,Object> hostTxn =  (HashMap<String,Object>)resHeader.get("HostTransaction");
                		
                		System.out.println(" hostTxn  : " + hostTxn );

                		String status  = (String)hostTxn.get("Status");
                		
                		respMap.put("Status", status);
                		
                		System.out.println(" status  : " + status );

                		HashMap<String,Object> body =  (HashMap<String,Object>)fixml.get("Body");
                		
                		System.out.println(" body  : " + body );

                		if("SUCCESS".equalsIgnoreCase(status))
                		{
                		
    	            		HashMap<String,Object> executeFinacleRes =  (HashMap<String,Object>)body.get("executeFinacleScriptResponse");
    	            		
    	            		System.out.println(" executeFinacleRes  : " + executeFinacleRes );
    	            		
    	            		HashMap<String,Object> executeFinacleCustomData =  (HashMap<String,Object>)executeFinacleRes.get("executeFinacleScript_CustomData");
    	            		
    	            		System.out.println(" executeFinacleCustomData  : " + executeFinacleCustomData );
    	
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
    	            		
    	            		System.out.println(" respMsg  : " + respMsg );
    	
    	            		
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
    	            		
    	            		System.out.println(" Error  : " + Error);
    	            		
    	            		HashMap<String,Object> FIBusinessException =  (HashMap<String,Object>)Error.get("FIBusinessException");
    	            		
    	            		HashMap<String,Object> ErrorDetail =  (HashMap<String,Object>)FIBusinessException.get("ErrorDetail");
    	            		
    	            		String errorDesc = (String)ErrorDetail.get("ErrorDesc");
    	            		
    	            		respMap.put("Error", Error.toString());
    	            		
    	            		respMap.put("ErrorDesc", errorDesc);
                		}
            		}
        			else
        				if("iCore_Customer_Account_Inquiry".equals(tagName))
        				{	
        					HashMap<String,Object> xml =  (HashMap<String,Object>)xmlMap.get("XML");
                    		
        					Object  obj =  xml.get("ActCode");
                    		
                    		String actCodeVal = "";
                    		
                    		if(null != obj &&  obj instanceof HashMap)
                        	{
                    			HashMap<String,Object> actCode =  (HashMap<String,Object>)xml.get("ActCode");
                    			
                    		  actCodeVal = (String)actCode.get("<<value>>");
                    			
                        	}
                        	else if(null != obj &&  obj instanceof String)
                        	{
                        		actCodeVal = (String)xml.get("ActCode");
                        		
                        	}
                    		
                    		respMap.put("ActCode", actCodeVal);
        		        		
        	        		if(xml.containsKey("PvtDataField125"))
        	        		{
        		        		HashMap<String,Object> PvtDataField125 =  (HashMap<String,Object>)xml.get("PvtDataField125");
        		        		
        		        		String PvtDataField125Value = (String)PvtDataField125.get("<<value>>");
        		        		
        		        		respMap.put("PvtDataField125", PvtDataField125Value);
        		        		
        		        		HashMap<String,Object> PvtDataField126 =  (HashMap<String,Object>)xml.get("PvtDataField126");
        		        		
        		        		String PvtDataField126Value = (String)PvtDataField126.get("<<value>>");
        		        		
        		        		respMap.put("PvtDataField126", PvtDataField126Value);
        	        		}
        				}
        				else if("iCore_Kyc_Inquiry".equals(tagName))
            			{
        					HashMap<String,Object> envEnvelope =  (HashMap<String,Object>)xmlMap.get("S:Envelope");
            				
                        	HashMap<String,Object> envBody =  (HashMap<String,Object>)envEnvelope.get("S:Body");
        	    					
        	    			HashMap<String,Object> execureServiceResponse =  (HashMap<String,Object>)envBody.get("ns0:executeServiceResponse");
                			
            				//HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");
                			
            				HashMap<String,Object> fiXML = null;
        					
        					Object obj = execureServiceResponse.get("executeServiceReturn");
                        	
                        	if(null != obj && obj instanceof HashMap)
                        	{
           	    				HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");

                            	//Logger.log(" executeServiceReturn  : " + executeServiceReturn  , "API_Integrations.java", "iCore_Kyc_Inquiry", null, Logger.INFO, groupId);

                            	if(executeServiceReturn.containsKey("<<value>>"))
                            	{
                                	//Logger.log("before  executeServiceReturn : " + executeServiceReturn , "API_Integrations.java", "iCore_Kyc_Inquiry", null, Logger.INFO, groupId);
               	    				
                                	String fixmlVal =  executeServiceReturn.get("<<value>>").toString();
               	    				
                                	fiXML =  new XmlParser().parseXML(fixmlVal);
               	    				
                                	fiXML =  (HashMap<String,Object>)fiXML.get("FIXML");
               	    				
               	    				//Logger.log("after  executeServiceReturn : " + fiXML , "API_Integrations.java", "iCore_Kyc_Inquiry", null, Logger.INFO, groupId);
               	    				
                            	}
                            	else
                            	{
                            		fiXML =  (HashMap<String,Object>)executeServiceReturn.get("FIXML");
                            	}
           	    				
           	    				//Logger.log(" fiXML  : " + fiXML  , "API_Integrations.java", "iCore_Kyc_Inquiry", null, Logger.INFO, groupId);
                        	}
                        	else if(null != obj && obj instanceof String)
                        	{
                        		String executeServiceReturn =  (String)execureServiceResponse.get("executeServiceReturn");
           	    				
                            	//Logger.log(" executeServiceReturn  : " + executeServiceReturn  , "API_Integrations.java", "iCore_Kyc_Inquiry", null, Logger.INFO, groupId);
                            	
                            	HashMap<String, Object> xmlMap1 = new XmlParser().parseXML(executeServiceReturn);
                            	
                            	//Logger.log("xmlMap : " + xmlMap1.toString() , "API_Integrations.java", "iCore_Kyc_Inquiry", null, Logger.INFO, groupId);
           	    				//
                            	fiXML =  (HashMap<String,Object>)xmlMap1.get("FIXML");
           	    				 
           	    				//Logger.log(" fiXML  : " + fiXML  , "API_Integrations.java", "iCore_Kyc_Inquiry", null, Logger.INFO, groupId);
                        	}
            				//HashMap<String,Object> fiXML =  (HashMap<String,Object>)executeServiceReturn.get("FIXML");
                        	

        	    			HashMap<String,Object> header =  (HashMap<String,Object>)fiXML.get("Header");
                    		
                    		HashMap<String,Object> resHeader =  (HashMap<String,Object>)header.get("ResponseHeader");
                    		
                    		HashMap<String,Object> hostTxn =  (HashMap<String,Object>)resHeader.get("HostTransaction");
                    		
                    		String status  = (String)hostTxn.get("Status");
                    		
                    		respMap.put("Status", status);
                			
            				HashMap<String,Object> body =  (HashMap<String,Object>)fiXML.get("Body");
                    		
            				HashMap<String,Object> executeFinacleRes =  (HashMap<String,Object>)body.get("executeFinacleScriptResponse");
                    		
            				HashMap<String,Object> executeFinacleCustomData =  (HashMap<String,Object>)executeFinacleRes.get("executeFinacleScript_CustomData");

                    		String mobile  		= executeFinacleCustomData.get("Mobile") == null ? "" : (String)executeFinacleCustomData.get("Mobile");
                    		String email 		= executeFinacleCustomData.get("Email") == null ? "" : (String)executeFinacleCustomData.get("Email");
                    		String homePh 		= executeFinacleCustomData.get("HomePh") == null ? "" : (String)executeFinacleCustomData.get("HomePh");
                    		String address1 	= executeFinacleCustomData.get("address1") == null ? "" : (String)executeFinacleCustomData.get("address1") ;
                    		String address2 	= executeFinacleCustomData.get("address2") == null ? "" :  (String)executeFinacleCustomData.get("address2");
                    		String city 		= executeFinacleCustomData.get("city") == null ? "" : (String)executeFinacleCustomData.get("city");
                    		String state 		= executeFinacleCustomData.get("state") == null ? "" : (String)executeFinacleCustomData.get("state");
                    		String cntry		= executeFinacleCustomData.get("cntry") == null ? "" : (String)executeFinacleCustomData.get("cntry");
                    		String pin 			= executeFinacleCustomData.get("pin") == null ? "" : (String)executeFinacleCustomData.get("pin");
                    		String commaddress1 = executeFinacleCustomData.get("commaddress1") == null ? "" : (String)executeFinacleCustomData.get("commaddress1");
                    		String commaddress2 = executeFinacleCustomData.get("commaddress2") == null ? "" : (String)executeFinacleCustomData.get("commaddress2");
                    		String commcity 	= executeFinacleCustomData.get("commcity") == null ? "" :  (String)executeFinacleCustomData.get("commcity");
                    		String commstate 	= executeFinacleCustomData.get("commstate") == null ? "" : (String)executeFinacleCustomData.get("commstate");
                    		String commcntry 	= executeFinacleCustomData.get("commcntry") == null ? "" : (String)executeFinacleCustomData.get("commcntry");
                    		String commpin 		= executeFinacleCustomData.get("commpin") == null ? "" : (String)executeFinacleCustomData.get("commpin");
                    		
                    		respMap.put("Mobile", mobile);	
                    		respMap.put("Email", email);	
                    		respMap.put("HomePh", homePh);
                    		respMap.put("address1", address1);	
                    		respMap.put("address2", address2);	
                    		respMap.put("city", city);	
                    		respMap.put("state", state);	
                    		respMap.put("cntry", cntry);	
                    		respMap.put("pin", pin);	
                    		respMap.put("commaddress1", commaddress1);	
                    		respMap.put("commaddress2", commaddress2);	
                    		respMap.put("commcity", commcity);	
                    		respMap.put("commstate", commstate);	
                    		respMap.put("commcntry", commcntry);	
                    		respMap.put("commpin", commpin);
            			}
        		}
        }
        catch(Throwable t)
		{
			System.out.println("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":");
		}

        return respMap;
    
	}
}
