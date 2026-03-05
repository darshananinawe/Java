package com.demo;

import java.io.StringReader;
import java.util.HashMap;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.api.remitGuru.component.util.XmlParser;



public class ParseFI_response {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String res = "<XML>\r\n" + 
				"	<MessageType>1210</MessageType>\r\n" + 
				"	<ProcCode>FI0022</ProcCode>\r\n" + 
				"	<ActCode>000</ActCode>\r\n" + 
				"	<FIXML\r\n" + 
				"		xmlns=\"http://www.finacle.com/fixml\"\r\n" + 
				"		xmlns:env=\"http://schemas.xmlsoap.org/soap/envelope/\"\r\n" + 
				"		xmlns:m=\"http://webservice.fiusb.ci.infosys.com\"\r\n" + 
				"		xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\">\r\n" + 
				"		<Header>\r\n" + 
				"			<ResponseHeader>\r\n" + 
				"				<RequestMessageKey>\r\n" + 
				"					<RequestUUID>48cc7d05-bcff-44e6-8be4-4b1961a722b3</RequestUUID>\r\n" + 
				"					<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n" + 
				"					<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + 
				"					<ChannelId>API</ChannelId>\r\n" + 
				"				</RequestMessageKey>\r\n" + 
				"				<ResponseMessageInfo>\r\n" + 
				"					<BankId>BM3</BankId>\r\n" + 
				"					<TimeZone/>\r\n" + 
				"					<MessageDateTime>2022-03-07T05:00:33.605</MessageDateTime>\r\n" + 
				"				</ResponseMessageInfo>\r\n" + 
				"				<UBUSTransaction>\r\n" + 
				"					<Id/>\r\n" + 
				"					<Status/>\r\n" + 
				"				</UBUSTransaction>\r\n" + 
				"				<HostTransaction>\r\n" + 
				"					<Id/>\r\n" + 
				"					<Status>SUCCESS</Status>\r\n" + 
				"				</HostTransaction>\r\n" + 
				"				<HostParentTransaction>\r\n" + 
				"					<Id/>\r\n" + 
				"					<Status/>\r\n" + 
				"				</HostParentTransaction>\r\n" + 
				"				<CustomInfo/>\r\n" + 
				"			</ResponseHeader>\r\n" + 
				"		</Header>\r\n" + 
				"		<Body>\r\n" + 
				"			<executeFinacleScriptResponse>\r\n" + 
				"				<ExecuteFinacleScriptOutputVO/>\r\n" + 
				"				<executeFinacleScript_CustomData>\r\n" + 
				"					<AccountNum>000401201875</AccountNum>\r\n" + 
				"					<CustId>558269853</CustId>\r\n" + 
				"					<DOB>01-01-1997</DOB>\r\n" + 
				"					<Joint_Holder_Record>\r\n" + 
				"						<SrNum>1</SrNum>\r\n" + 
				"						<JointType>M</JointType>\r\n" + 
				"						<JT_Name>RAM PAI &amp; VEENA</JT_Name>\r\n" + 
				"						<cust_id>558269853</cust_id>\r\n" + 
				"						<JT_DOB>01-01-1997</JT_DOB>\r\n" + 
				"					</Joint_Holder_Record>\r\n" + 
				"					<Joint_Holder_Record>\r\n" + 
				"						<SrNum>2</SrNum>\r\n" + 
				"						<JointType>J</JointType>\r\n" + 
				"						<JT_Name>VEENA PAI</JT_Name>\r\n" + 
				"						<cust_id>558269854</cust_id>\r\n" + 
				"						<JT_DOB>01-01-1997</JT_DOB>\r\n" + 
				"					</Joint_Holder_Record>\r\n" + 
				"				</executeFinacleScript_CustomData>\r\n" + 
				"			</executeFinacleScriptResponse>\r\n" + 
				"		</Body>\r\n" + 
				"	</FIXML>\r\n" + 
				"</XML>";
		 /*res = "<XML>\r\n" + 
		 		"	<MessageType>1210</MessageType>\r\n" + 
		 		"	<ProcCode>FI0022</ProcCode>\r\n" + 
		 		"	<ActCode>000</ActCode>\r\n" + 
		 		"	<FIXML\r\n" + 
		 		"		xmlns=\"http://www.finacle.com/fixml\"\r\n" + 
		 		"		xmlns:env=\"http://schemas.xmlsoap.org/soap/envelope/\"\r\n" + 
		 		"		xmlns:m=\"http://webservice.fiusb.ci.infosys.com\"\r\n" + 
		 		"		xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\">\r\n" + 
		 		"		<Header>\r\n" + 
		 		"			<ResponseHeader>\r\n" + 
		 		"				<RequestMessageKey>\r\n" + 
		 		"					<RequestUUID>48cc7d05-bcff-44e6-8be4-4b1961a722b3</RequestUUID>\r\n" + 
		 		"					<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n" + 
		 		"					<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + 
		 		"					<ChannelId>API</ChannelId>\r\n" + 
		 		"				</RequestMessageKey>\r\n" + 
		 		"				<ResponseMessageInfo>\r\n" + 
		 		"					<BankId>BM3</BankId>\r\n" + 
		 		"					<TimeZone/>\r\n" + 
		 		"					<MessageDateTime>2022-03-07T05:00:33.605</MessageDateTime>\r\n" + 
		 		"				</ResponseMessageInfo>\r\n" + 
		 		"				<UBUSTransaction>\r\n" + 
		 		"					<Id/>\r\n" + 
		 		"					<Status/>\r\n" + 
		 		"				</UBUSTransaction>\r\n" + 
		 		"				<HostTransaction>\r\n" + 
		 		"					<Id/>\r\n" + 
		 		"					<Status>SUCCESS</Status>\r\n" + 
		 		"				</HostTransaction>\r\n" + 
		 		"				<HostParentTransaction>\r\n" + 
		 		"					<Id/>\r\n" + 
		 		"					<Status/>\r\n" + 
		 		"				</HostParentTransaction>\r\n" + 
		 		"				<CustomInfo/>\r\n" + 
		 		"			</ResponseHeader>\r\n" + 
		 		"		</Header>\r\n" + 
		 		"		<Body>\r\n" + 
		 		"			<executeFinacleScriptResponse>\r\n" + 
		 		"				<ExecuteFinacleScriptOutputVO/>\r\n" + 
		 		"				<executeFinacleScript_CustomData>\r\n" + 
		 		"					<AccountNum>000401201875</AccountNum>\r\n" + 
		 		"					<CustId>558269853</CustId>\r\n" + 
		 		"					<DOB>01-01-1997</DOB>\r\n" + 
		 		"					<Joint_Holder_Record>\r\n" + 
		 		"						<SrNum>1</SrNum>\r\n" + 
		 		"						<JointType>M</JointType>\r\n" + 
		 		"						<JT_Name>Ratna Sen JT</JT_Name>\r\n" + 
		 		"						<cust_id>558269853</cust_id>\r\n" + 
		 		"						<JT_DOB>01-01-1997</JT_DOB>\r\n" + 
		 		"					</Joint_Holder_Record>\r\n" + 
		 		"				</executeFinacleScript_CustomData>\r\n" + 
		 		"			</executeFinacleScriptResponse>\r\n" + 
		 		"		</Body>\r\n" + 
		 		"	</FIXML>\r\n" + 
		 		"</XML>";*/
		res = "<XML>\r\n" + 
				"	<MessageType>1210</MessageType>\r\n" + 
				"	<ProcCode>FI0022</ProcCode>\r\n" + 
				"	<ActCode>000</ActCode>\r\n" + 
				"	<FIXML\r\n" + 
				"		xmlns=\"http://www.finacle.com/fixml\"\r\n" + 
				"		xmlns:env=\"http://schemas.xmlsoap.org/soap/envelope/\"\r\n" + 
				"		xmlns:m=\"http://webservice.fiusb.ci.infosys.com\"\r\n" + 
				"		xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\">\r\n" + 
				"		<Header>\r\n" + 
				"			<ResponseHeader>\r\n" + 
				"				<RequestMessageKey>\r\n" + 
				"					<RequestUUID>48cc7d05-bcff-44e6-8be4-4b1961a722b3</RequestUUID>\r\n" + 
				"					<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n" + 
				"					<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n" + 
				"					<ChannelId>API</ChannelId>\r\n" + 
				"				</RequestMessageKey>\r\n" + 
				"				<ResponseMessageInfo>\r\n" + 
				"					<BankId>BM3</BankId>\r\n" + 
				"					<TimeZone/>\r\n" + 
				"					<MessageDateTime>2022-03-07T05:00:33.605</MessageDateTime>\r\n" + 
				"				</ResponseMessageInfo>\r\n" + 
				"				<UBUSTransaction>\r\n" + 
				"					<Id/>\r\n" + 
				"					<Status/>\r\n" + 
				"				</UBUSTransaction>\r\n" + 
				"				<HostTransaction>\r\n" + 
				"					<Id/>\r\n" + 
				"					<Status>SUCCESS</Status>\r\n" + 
				"				</HostTransaction>\r\n" + 
				"				<HostParentTransaction>\r\n" + 
				"					<Id/>\r\n" + 
				"					<Status/>\r\n" + 
				"				</HostParentTransaction>\r\n" + 
				"				<CustomInfo/>\r\n" + 
				"			</ResponseHeader>\r\n" + 
				"		</Header>\r\n" + 
				"		<Body>\r\n" + 
				"			<executeFinacleScriptResponse>\r\n" + 
				"				<ExecuteFinacleScriptOutputVO/>\r\n" + 
				"				<executeFinacleScript_CustomData>\r\n" + 
				"					<AccountNum>000401201875</AccountNum>\r\n" + 
				"					<CustId>558269853</CustId>\r\n" + 
				"					<DOB>01-01-1997</DOB>\r\n" + 
				"					<Joint_Holder_Record>\r\n" + 
				"						<SrNum>1</SrNum>\r\n" + 
				"						<JointType>M</JointType>\r\n" + 
				"						<JT_Name>MANDEEP PRADEEP SETHI JT</JT_Name>\r\n" + 
				"						<cust_id>558269853</cust_id>\r\n" + 
				"						<JT_DOB>01-01-1997</JT_DOB>\r\n" + 
				"					</Joint_Holder_Record>\r\n" + 
				"					<Joint_Holder_Record>\r\n" + 
				"						<SrNum>2</SrNum>\r\n" + 
				"						<JointType>J</JointType>\r\n" + 
				"						<JT_Name>PRADEEP SETHI</JT_Name>\r\n" + 
				"						<cust_id>558269854</cust_id>\r\n" + 
				"						<JT_DOB>01-01-1997</JT_DOB>\r\n" + 
				"					</Joint_Holder_Record>\r\n" + 
				"				</executeFinacleScript_CustomData>\r\n" + 
				"			</executeFinacleScriptResponse>\r\n" + 
				"		</Body>\r\n" + 
				"	</FIXML>\r\n" + 
				"</XML>";
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		if(null != res && !"".equals(res))
		{
			try 
			{
				parsedResponse = convertXMLToHashMap(res,"IUK", "FI_BENE");
			} 
			catch (Throwable t) 
			{
				System.out.println("Error while parsing imps response");
			}
		}
		
		System.out.println("parsedResponse :"+parsedResponse);
		
		//System.out.println("parsedResponse : " + parsedResponse);	
		//System.out.println("parsedResponse : " + parsedResponse.get("JT_Name0"));	
		
		String actCode =  parsedResponse.get("ActCode") == null ? ""  : parsedResponse.get("ActCode");
		String accNum = parsedResponse.get("AccountNum")== null ? ""  : parsedResponse.get("AccountNum");
		String custId = parsedResponse.get("CustId") == null ? ""  : parsedResponse.get("CustId");
		String dob = parsedResponse.get("DOB") == null ? ""  : parsedResponse.get("DOB");
		String jtName = parsedResponse.get("JT_Name0")== null ? ""  : parsedResponse.get("JT_Name0");
		String jtCustId = parsedResponse.get("cust_id0") == null ? ""  : parsedResponse.get("cust_id0");
		String jtDob = parsedResponse.get("JT_DOB0") == null ? ""  : parsedResponse.get("JT_DOB0");
		String jtName1 = parsedResponse.get("JT_Name1")== null ? ""  : parsedResponse.get("JT_Name1");
		String jtCustId1 = parsedResponse.get("cust_id1") == null ? ""  : parsedResponse.get("cust_id1");
		String jtDob1 = parsedResponse.get("JT_DOB1") == null ? ""  : parsedResponse.get("JT_DOB1");
		String jtName2 = parsedResponse.get("JT_Name2")== null ? ""  : parsedResponse.get("JT_Name2");
		String jtCustId2 = parsedResponse.get("cust_id2") == null ? ""  : parsedResponse.get("cust_id2");
		String jtDob2 = parsedResponse.get("JT_DOB2") == null ? ""  : parsedResponse.get("JT_DOB2");
		String jtName3 = parsedResponse.get("JT_Name3")== null ? ""  : parsedResponse.get("JT_Name3");
		String jtCustId3 = parsedResponse.get("cust_id3") == null ? ""  : parsedResponse.get("cust_id3");
		String jtDob3 = parsedResponse.get("JT_DOB3") == null ? ""  : parsedResponse.get("JT_DOB3");

		String jhName = "", jh1Name = "", jh2Name = "", jh3Name = "";
		HashMap<String, String> map = new HashMap<String, String>();
		
		String firstName ="VEENA",lastName ="VEENA",resDOB="";
	
		map.put("actCode", actCode);
		map.put("AccountNum", accNum);
		map.put("CustId", custId);
		map.put("DOB", dob);
		map.put("JT_Name", jtName);
		map.put("JT_cust_id", jtCustId);
		map.put("JT_DOB", jtDob);
		map.put("JT_Name1", jtName1);
		map.put("JT_cust_id1", jtCustId1);
		map.put("JT_DOB1", jtDob1);
		map.put("JT_Name2", jtName2);
		map.put("JT_cust_id2", jtCustId2);
		map.put("JT_DOB2", jtDob2);
		map.put("JT_Name3", jtName3);
		map.put("JT_cust_id3", jtCustId3);
		map.put("JT_DOB3", jtDob3);
		
		System.out.println(map.get("JT_Name"));
		
		String matchedName = "PRADEEP SETHI JT";
		
		if(((map.get("JT_Name").toUpperCase()).indexOf(matchedName) > -1))
		{
			System.out.println("in if 1");
			resDOB = map.get("JT_DOB");
		}
		else if(((map.get("JT_Name1").toUpperCase()).indexOf(matchedName) > -1))
		{
			System.out.println("in if 2");
			resDOB = map.get("JT_DOB1");
		}
		else if(((map.get("JT_Name2").toUpperCase()).indexOf(matchedName) > -1))
		{
			System.out.println("in if 3");
			resDOB = map.get("JT_DOB2");
		}
		else if(((map.get("JT_Name3").toUpperCase()).indexOf(matchedName) > -1))
		{
			System.out.println("in if 4");
			resDOB = map.get("JT_DOB3");
		}
		
		System.out.println("resDOB :"+resDOB);
		
	}
	
	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception
	{

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        //System.out.println("xmlString :"+xmlString);
        
        try
        {
        	//Logger.log("tagName : " + tagName +  " actual Response  : " + xmlString  , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	///Logger.log("xmlMap : " + xmlMap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		
        		if("FI_BENE".equals(tagName))
        		{
        			HashMap<String,Object> xml =  (HashMap<String,Object>)xmlMap.get("XML");
        			
        			HashMap<String,Object> fixml = null;
    		        
    		        respMap.put("ActCode", (String)xml.get("ActCode"));
    		        
    		        if(xml.containsKey("SOAPMessage"))
    		        {
    		        	HashMap<String,Object> soapMessage =  (HashMap<String,Object>)xml.get("SOAPMessage");
	    		    	
	    				HashMap<String,Object> envEnvelope =  (HashMap<String,Object>)soapMessage.get("env:Envelope");
	    				
	    				HashMap<String,Object> envBody =  (HashMap<String,Object>)envEnvelope.get("env:Body");
	    				
	    				HashMap<String,Object> execureServiceResponse =  (HashMap<String,Object>)envBody.get("m:executeServiceResponse");
	    				
	    				HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");
	    				
	    				 fixml =  (HashMap<String,Object>)executeServiceReturn.get("FIXML");
	    		    }
    		        else
    		        {
    		        	 fixml =  (HashMap<String,Object>)xml.get("FIXML");
    		        }
    				
    				HashMap<String,Object> body =  (HashMap<String,Object>)fixml.get("Body");
    				
    				HashMap<String,Object> executeFinacleScriptResponse =  (HashMap<String,Object>)body.get("executeFinacleScriptResponse");
    				
    				HashMap<String,Object> executeFinacleScript_CustomData =  (HashMap<String,Object>)executeFinacleScriptResponse.get("executeFinacleScript_CustomData");
    				
    				//System.out.println("executeFinacleScript_CustomData:"+executeFinacleScript_CustomData);
    				
    				respMap.put("AccountNum", (String)executeFinacleScript_CustomData.get("AccountNum"));
    				respMap.put("CustId", (String)executeFinacleScript_CustomData.get("CustId"));
    				respMap.put("DOB", (String)executeFinacleScript_CustomData.get("DOB"));
    				
    				//System.out.println("executeFinacleScriptResponse :"+executeFinacleScriptResponse.get("executeFinacleScript_CustomData"));
    				
    				System.out.println("till document ");
    				DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    		        DocumentBuilder builder = factory.newDocumentBuilder();

    		        Document document = builder.parse(new InputSource(new StringReader(xmlString)));

    		         NodeList list = document.getElementsByTagName("Joint_Holder_Record");

    		         for (int i = 0; i < list.getLength(); i++) {

    		             Node node = list.item(i);

    		             if (node.getNodeType() == Node.ELEMENT_NODE) {

    		                 Element element = (Element) node;

    		                                  // get text
    		                 String SrNum = element.getElementsByTagName("SrNum").item(0).getFirstChild().getNodeValue();
    		                 String JointType = element.getElementsByTagName("JointType").item(0).getFirstChild().getNodeValue();
    		                 String JT_Name = element.getElementsByTagName("JT_Name").item(0).getFirstChild().getNodeValue();
    		                 String cust_id = element.getElementsByTagName("cust_id").item(0).getFirstChild().getNodeValue();
    		                 String JT_DOB = element.getElementsByTagName("JT_DOB").item(0).getFirstChild().getNodeValue();
    		                 
    		                 respMap.put("JT_Name"+i,JT_Name);
    		                 respMap.put("JT_DOB"+i,JT_DOB);
    		                 respMap.put("cust_id"+i,cust_id);
    		             }
    		         }
        		}
        	}
        }
        catch(Throwable t)
		{
			//Logger.log("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
		}

        return respMap;
	} 
	
	private static String getSplittedName(String sName)
	{
		String name = "", beneFirstName = "", beneMiddleName = "", beneLastName = "";
		
		if(sName.indexOf(" ") > -1)
		{
			String temp[] = sName.split(" ",-1);
			
			if(temp.length == 3)
			{
				beneFirstName = temp[0]+"~";
				beneMiddleName = temp[1]+"~";
				beneLastName = temp[2]+"~";
				
				name = "~"+beneFirstName+" "+beneMiddleName+"~"+beneLastName;
				
			}
			else if(temp.length == 2)
			{
				beneFirstName = temp[0]+"~";
				beneLastName = temp[1]+"~";
				name = "~"+beneFirstName+" "+"~"+beneLastName;
			}
			else
			{
				beneFirstName = temp[0]+"~";
				name = "~"+beneFirstName;
			}
		}
		else
		{
			beneFirstName = sName;
			name = "~"+beneFirstName;
		}
		
		return name;
	}

}
