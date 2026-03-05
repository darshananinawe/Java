package com.demo;

import java.util.HashMap;

import com.api.remitGuru.component.util.XmlParser;

public class WTRParse {

	public static void main(String[] args) {
		// TODO Auto-generated method stub 

		String res = "<XML>\r\n" + 
				"	<MessageType>1210</MessageType>\r\n" + 
				"	<ProcCode>FI0061</ProcCode>\r\n" + 
				"	<ActCode>000</ActCode>\r\n" + 
				"	<SOAPMessage>\r\n" + 
				"		<S:Envelope\r\n" + 
				"			xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\">\r\n" + 
				"			<S:Body>\r\n" + 
				"				<ns0:executeServiceResponse\r\n" + 
				"					xmlns:ns0=\"http://webservice.fiusb.ci.infosys.com\">\r\n" + 
				"					<executeServiceReturn\r\n" + 
				"						xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\"\r\n" + 
				"						xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:type=\"xsd:string\">\r\n" + 
				"						<FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\"\r\n" + 
				"							xmlns=\"http://www.finacle.com/fixml\"\r\n" + 
				"							xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n" + 
				"							<Header>\r\n" + 
				"								<ResponseHeader>\r\n" + 
				"									<RequestMessageKey>\r\n" + 
				"										<RequestUUID>ORP_17857Gff5vffG2442</RequestUUID>\r\n" + 
				"										<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n" + 
				"										<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + 
				"										<ChannelId>ORP</ChannelId>\r\n" + 
				"									</RequestMessageKey>\r\n" + 
				"									<ResponseMessageInfo>\r\n" + 
				"										<BankId>BM3</BankId>\r\n" + 
				"										<TimeZone>GMT+05:30</TimeZone>\r\n" + 
				"										<MessageDateTime>2023-11-22T09:37:27.809</MessageDateTime>\r\n" + 
				"									</ResponseMessageInfo>\r\n" + 
				"									<UBUSTransaction>\r\n" + 
				"										<Id/>\r\n" + 
				"										<Status/>\r\n" + 
				"									</UBUSTransaction>\r\n" + 
				"									<HostTransaction>\r\n" + 
				"										<Id/>\r\n" + 
				"										<Status>SUCCESS</Status>\r\n" + 
				"									</HostTransaction>\r\n" + 
				"									<HostParentTransaction>\r\n" + 
				"										<Id/>\r\n" + 
				"										<Status/>\r\n" + 
				"									</HostParentTransaction>\r\n" + 
				"									<CustomInfo/>\r\n" + 
				"								</ResponseHeader>\r\n" + 
				"							</Header>\r\n" + 
				"							<Body>\r\n" + 
				"								<executeFinacleScriptResponse>\r\n" + 
				"									<ExecuteFinacleScriptOutputVO></ExecuteFinacleScriptOutputVO>\r\n" + 
				"									<executeFinacleScript_CustomData>\r\n" + 
				"										<CustomerStatusCode>HNSSA</CustomerStatusCode>\r\n" + 
				"										<freezeCode>D</freezeCode>\r\n" + 
				"										<freezeReasonCode>WTR</freezeReasonCode>\r\n" + 
				"										<freezeReasonCode2></freezeReasonCode2>\r\n" + 
				"										<freezeReasonCode3></freezeReasonCode3>\r\n" + 
				"										<freezeReasonCode4></freezeReasonCode4>\r\n" + 
				"										<freezeReasonCode5></freezeReasonCode5>\r\n" + 
				"										<schemeCode>SBGEN</schemeCode>\r\n" + 
				"										<accountStatus>D</accountStatus>\r\n" + 
				"									</executeFinacleScript_CustomData>\r\n" + 
				"								</executeFinacleScriptResponse>\r\n" + 
				"							</Body>\r\n" + 
				"						</FIXML>\r\n" + 
				"					</executeServiceReturn>\r\n" + 
				"				</ns0:executeServiceResponse>\r\n" + 
				"			</S:Body>\r\n" + 
				"		</S:Envelope>\r\n" + 
				"	</SOAPMessage>\r\n" + 
				"</XML>";
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		if(null != res && !"".equals(res))
		{
			try 
			{
				parsedResponse = convertXMLToHashMap(res, "ICA", "WTR_Integration");
			} 
			catch (Throwable t) 
			{
				t.printStackTrace();
			}
			
			System.out.println("parsedResponse :"+parsedResponse);
		}
		
		
	}
	
	public static HashMap<String, String> convertXMLToHashMap(String xmlString,String groupId,String tagName) throws Exception 
	{

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
				if("WTR_Integration".equals(tagName))
				{		
					 HashMap<String,Object> xml =  (HashMap<String,Object>)xmlMap.get("XML");
	        		
						String actCode = (String)xml.get("ActCode");
	                	
	                	System.out.println("Inside 2");
	                	
	                	respMap.put("ActCode", actCode);
		        		
	        		
	        			HashMap<String,Object> SOAPMessagess =  (HashMap<String,Object>)xml.get("SOAPMessage");
                		HashMap<String,Object> envEnvelope =  (HashMap<String,Object>)SOAPMessagess.get("S:Envelope");
	    				HashMap<String,Object> envBody =  (HashMap<String,Object>)envEnvelope.get("S:Body");
	    				HashMap<String,Object> execureServiceResponse =  (HashMap<String,Object>)envBody.get("ns0:executeServiceResponse");
	    				HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");
						HashMap<String,Object> FIXML =(HashMap<String,Object>)executeServiceReturn.get("FIXML");
						HashMap<String,Object> Header =(HashMap<String,Object>)FIXML.get("Header");
						HashMap<String,Object> ResponseHeader =(HashMap<String,Object>)Header.get("ResponseHeader");
						HashMap<String,Object> HostTransaction =(HashMap<String,Object>)ResponseHeader.get("HostTransaction");
	            		
	            		String status  = (String)HostTransaction.get("Status");
	            		
	            		respMap.put("Status",status);
	            		
	            		HashMap<String,Object> Body =  (HashMap<String,Object>)FIXML.get("Body");
	            		HashMap<String,Object> executeFinacleScriptResponse =(HashMap<String,Object>)Body.get("executeFinacleScriptResponse");
	            		HashMap<String,Object> executeFinacleScript_CustomData =(HashMap<String,Object>)executeFinacleScriptResponse.get("executeFinacleScript_CustomData");
	            		
	            		String freezeCodeval = (String)executeFinacleScript_CustomData.get("freezeCode");
	            		
	            		respMap.put("freezeCode", freezeCodeval);
	            		
	            		System.out.println("freezeCode 1:"+freezeCodeval);
	            		
	            		HashMap<String,Object> freezeReasonCode =  (HashMap<String,Object>)executeFinacleScript_CustomData.get("freezeReasonCode");
	            		String freezeReasonCodeval = (String)freezeReasonCode.get("<<value>>");
	            		respMap.put("freezeReasonCode", freezeReasonCodeval);
	            		
	            		HashMap<String,Object> freezeReasonCode2 =  (HashMap<String,Object>)executeFinacleScript_CustomData.get("freezeReasonCode2");
	            		String freezeReasonCode2val = (String)freezeReasonCode2.get("<<value>>");
	            		respMap.put("freezeReasonCode2", freezeReasonCode2val);
	            		
	            		HashMap<String,Object> freezeReasonCode3 =  (HashMap<String,Object>)executeFinacleScript_CustomData.get("freezeReasonCode3");
	            		String freezeReasonCode3val = (String)freezeReasonCode3.get("<<value>>");
	            		respMap.put("freezeReasonCode3", freezeReasonCode3val);
	            		
	            		HashMap<String,Object> freezeReasonCode4 =  (HashMap<String,Object>)executeFinacleScript_CustomData.get("freezeReasonCode4");
	            		String freezeReaCode4val = (String)freezeReasonCode4.get("<<value>>");
	            		respMap.put("freezeReasonCode4", freezeReaCode4val);
	            		
	            		HashMap<String,Object> freezeReasonCode5 =  (HashMap<String,Object>)executeFinacleScript_CustomData.get("freezeReasonCode5");
	            		String freezeReaCode5val = (String)freezeReasonCode5.get("<<value>>");
	            		respMap.put("freezeReasonCode5", freezeReaCode5val);

    		        
				}
        	}
        }
        catch(Throwable t)
		{
        	t.printStackTrace();
        }

        return respMap;
    }

}
