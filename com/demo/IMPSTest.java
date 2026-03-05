package com.demo;

import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.api.remitGuru.component.util.XmlParser;

public class IMPSTest {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		
		String res = "<XML>\r\n" + 
				"		                <MessageType>1210</MessageType>\r\n" + 
				"		                <ProcCode>P2A001</ProcCode>\r\n" + 
				"		                <ActCode>000</ActCode>\r\n" + 
				"		                <ImpsResponse><ActCode>0</ActCode><Response>Transaction Successful</Response><BankRRN>307223148322</BankRRN><BeneName>SUMEET CHHIBBAR     </BeneName><TranRefNo>ORP00000001</TranRefNo></ImpsResponse>\r\n" + 
				"		            </XML>\r\n" + 
				"		        ";
		String groupid = "IUK";
		String actCode = "",responseText = "",beneName = "", bankRRN ="", beneMiddleName = "",status = "P",beneFirstName = "NA",beneLastName = "NA";
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		try 
		{
			parsedResponse = convertXMLToHashMap(res,groupid,"IMPS");
		} 
		catch (Throwable t) 
		{
			//Logger.log("Error while parsing imps response", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupid);
		}
		
		//Logger.log("parsedResponse : " + parsedResponse , "API_Integrations.java", "API_Integrations", null, Logger.INFO,groupid);	
		
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			actCode = parsedResponse.get("ActCode") == null ? ""  : parsedResponse.get("ActCode");
			responseText = parsedResponse.get("Response") == null ? ""  : parsedResponse.get("Response");
			beneName = parsedResponse.get("BeneName")== null ? ""  : parsedResponse.get("BeneName");
			bankRRN = parsedResponse.get("BankRRN") == null ? ""  : parsedResponse.get("BankRRN");
		}
		
		System.out.println("parsedResponse "+parsedResponse);
		
		//beneName = beneName.trim();
		
		if(beneName.indexOf(" ") > -1)
		{
			String temp1[] = beneName.split(" ",-1);
			
			if(temp1.length == 3)
			{
				beneFirstName = temp1[0];
				beneMiddleName = temp1[1];
				beneLastName = temp1[2];
			}
			else if(temp1.length == 2)
			{
				beneFirstName = temp1[0];
				beneLastName = temp1[1];
			}
			else
			{
				beneFirstName = temp1[0];
			}
		}
		else
		{
			beneFirstName = beneName;
		}
		
		System.out.println("beneName :"+beneName+"\n: beneFirstName :"+beneFirstName+":\n beneMiddleName :"+beneMiddleName+"\n: beneLastName :"+beneLastName);
	}
	
	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	
        	//System.out.println("tagName : " + tagName +  " actual Response  : " + xmlString );
        	
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		//System.out.println("xmlMap : " + xmlMap.toString());
        		if("IMPS".equals(tagName))
	        	{
        			HashMap<String,Object> xml =  (HashMap<String,Object>)xmlMap.get("XML");
					
					String actCodeVal = (String)xml.get("ActCode");
					
					respMap.put("ActCode", actCodeVal);
					
					HashMap<String,Object> impsRes =  (HashMap<String,Object>)xml.get("ImpsResponse");
					
					/*String response =  (String)impsRes.get("Response");
					String bankRRN = (String)impsRes.get("BankRRN");
					String beneName = (String)impsRes.get("BeneName");
					String tranRefNo = (String)impsRes.get("TranRefNo");
					
					respMap.put("ActCode", actCodeVal);
					respMap.put("Response", response);
					respMap.put("BankRRN", bankRRN);
					respMap.put("BeneName", beneName);
					respMap.put("TranRefNo", tranRefNo);*/
					
					if(null != impsRes)
					{
						for(Map.Entry<String,Object> m: impsRes.entrySet())
		        		{
		        			respMap.put(m.getKey(), (String)m.getValue());
		        		}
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

	private static HashMap<String, String> parseIMPSResponse(String xmlString ,String groupId)
	{
		HashMap<String, String> values = new HashMap<>();
		 Document xml = convertStringToDocument(xmlString,groupId);
	        Node user = xml.getFirstChild();
	        NodeList childs = user.getChildNodes();
	        Node child;
	        for (int i = 0; i < childs.getLength(); i++) {
	            child = childs.item(i);
	            values.put(child.getNodeName(), child.getTextContent());
	        }
		return values;
	}
	
	public static Document convertStringToDocument(String xmlStr,String groupId) {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder;
        try 
        {
            builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(
                    xmlStr)));
            return doc;
        }  catch (Throwable t) 
		 {
			 //Logger.log("Error in convertStringToDocument", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
		 }
        return null;
    }
}
