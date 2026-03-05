package com.api.remitGuru.component.util;

import javax.xml.bind.JAXBException;



public class Random {

    /**
     * @param args
     * @throws JAXBException 
     */
    public static void main(String[] args) throws JAXBException {
        /*HashMap<String, String> values = new HashMap<String, String>();
        String xmlString ="<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>  <ImpsResponse>  <ActCode>0</ActCode>  <Response>sample response</Response>  <BeneName>Rahul Injamuri</BeneName>  <TranRefNo>IUK560c93e0a9934b3a8c49d8b5af8e7682</TranRefNo>  <BankRRN>RRN1234567890</BankRRN>  </ImpsResponse>";
        
        StringReader sr = new StringReader(xmlString);
        JAXBContext jaxbContext = JAXBContext.newInstance(ImpsResponse.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        ImpsResponse response = (ImpsResponse) unmarshaller.unmarshal(sr);
       
        System.out.println(response);
        
        
       // ImpsResponse response = (ImpsResponse) Random.getOBjectFromXmlString(xmlString, ImpsResponse.class);
        //System.out.println(response);
        xmlString = xmlString.replaceAll("(\r\n|\n\r|\r|\n)", "");
        Document xml = convertStringToDocument(xmlString);
        Node user = xml.getFirstChild();
        NodeList childs = user.getChildNodes();
        Node child;
        for (int i = 0; i < childs.getLength(); i++) {
            child = childs.item(i);
            System.out.println(child.getNodeName());
            System.out.println(child.getTextContent());
            values.put(child.getNodeName(), child.getTextContent());
        }
        
        System.out.println(values.toString());*/
    	
    	/*System.out.println(padSpaceZero("12345", 11, " "));
    	
    	System.out.println(RGUtil.getFomattedDate("yyyyMMDDHHmmss", new Date()));*/
    	
    /*	
    	String finalResponse = "";
    	
    	finalResponse = Random.padSpaceZero("1210", 4," ") + Random.padSpaceZero("32201075779", 19," ") + Random.padSpaceZero("820000", 6," ") + Random.padSpaceZero("0", 16," ") + Random.padSpaceZero("54f7bbff21d4", 12," ") + Random.padSpaceZero("20201202191412", 14," ") + Random.padSpaceZero("20201202", 8," ") + Random.padSpaceZero("10", 11," ") + Random.padSpaceZero("000", 3," ") + Random.padSpaceZero("+0000000000000000+0000000000000000+0000000000000000+0000000000000000+0000000000000000INR", 83," ") + Random.padSpaceZero("INT", 3," ") + Random.padSpaceZero("IRM", 3," ") + Random.padSpaceZero("123456789", 9," ") + Random.padSpaceZero("Rahul Injamuri", 80," ") + Random.padSpaceZero("Rahul Injamuri", 80," ") + Random.padSpaceZero("20201202", 8," ") + Random.padSpaceZero("SBNRE", 5," ") + Random.padSpaceZero("SBA", 3," ") + Random.padSpaceZero("A", 1," ") ;
    	
    	
    	System.out.println(finalResponse);
    	String res = "1210rahulInjamuri  23243210 avcd ICICI";
    	*/
    	//String status = "~~~~~";
    	
    	
    	//String insertResult = "",reference = "",apiStatus = "",event = "",verificationUrl = "";
		
		//respMsg + "~"+ insertResult+ "~" +reference + "~" +apiStatus + "~"+event+ "~"+verificationUrl;
	/*	if(status.indexOf("~") > -1)
		{
			String temp[] = status.split("~");
			
			insertResult = status.split("~", -1)[1];			
			reference = status.split("~", -1)[2];
			apiStatus = status.split("~", -1)[3];
			event = status.split("~", -1)[4];
			verificationUrl = status.split("~", -1)[5];
			status = status.split("~", -1)[0];    
		}
		*/
    	
    
    	/*

		String deliveryMode = "IVR|";
		
	//	System.out.println(deliveryMode.substring(0, deliveryMode.length() - 1));
		
		
		ArrayList<String> passwordData = new ArrayList<>();
		passwordData.add("");
		passwordData.add("User");
		passwordData.add("");
		passwordData.add(""); //loginId
		passwordData.add("");
		passwordData.add("SEND");
		
		System.out.println(passwordData.size());
		
    	//System.out.println(status);
    /*	String response1 = "7123456789~~SU~~a024123c-84ff-4fb5-9d76-317d3cdb07d4";
    	String eotpId = "",actCode = "",receviedOtp = "",status = "",integrationFlag = "";
		
		if(response1.indexOf("~") > -1)
		{
			String temp[] = response1.split("~");
			
			integrationFlag = temp[0];
			eotpId =  temp[1];
			status = temp[2];
			actCode = response1.split("~", -1)[1];
			receviedOtp = temp[4];
		}
		
		System.out.println(eotpId);
		System.out.println("actCode :" +actCode );*/
    	/*StringBuffer sb = new StringBuffer(data);
    	
    	String name = Random.generateSubString(sb, 10);
    	
    	System.out.println(name);
    	System.out.println(sb);*/
    	
		
	/*	HashMap<String, String> parsedResponse = new HashMap<>();
				
		String finalResponse = res;
		
		int index = 0;
		
		parsedResponse.put("messageId", Random.getSubStrig(res, index,index + 4));
		
		index = index + 4;
		//finalResponse = finalResponse.substring(4);
		
		
		parsedResponse.put("name", Random.getSubStrig(res, index,index + 15));
		
		//finalResponse = finalResponse.substring(15);
		
		index = index + 15;
		
		parsedResponse.put("processingCode", Random.getSubStrig(res, index,index + 6));
		
		//finalResponse = finalResponse.substring(6);
		index = index + 6;
		
		parsedResponse.put("amount", Random.getSubStrig(res, index,index + 3));
		
		//finalResponse = finalResponse.substring(3);
		index = index + 3;
		
			
		System.out.println(parsedResponse);
		
		System.out.println(index);*/
    }

	
    
  /*  public static Object getOBjectFromXmlString(String xmlString,Class<?> className) throws javax.xml.bind.JAXBException 
    {
    	 StringReader sr = new StringReader(xmlString);
    	 javax.xml.bind.JAXBContext jaxbContext = javax.xml.bind.JAXBContext.newInstance(className);
    	 javax.xml.bind.Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();  
   
       return unmarshaller.unmarshal(sr);
    }*/
	
	
	public static String padSpaceZero(String data, int len, String str)
	{
		String temp = "";
		for(int i=0; i<len-data.length(); i++)
			temp += str;
		if(str.equals("0"))
			return temp+data;
		else
			return data+temp;
	}
	
	public static String generateSubString(StringBuffer actual,int length)
	{
		System.out.println(actual);
		
		String value = actual.substring(0, length);
		//actual.substring(length);
		actual = new StringBuffer(actual.substring(length));
		
		System.out.println(actual);
		return value;
		
	}
	
	public static String getSubStrig(String dataStr, int sIndex, int eIndex)
	{
		String res = "";
		
		try
		{
			if(dataStr.length() >= sIndex && dataStr.length() >= eIndex)
			{
				res = dataStr.substring(sIndex, eIndex);
			}
			else
			{
				System.out.println("Invalid index");
			}
		}
		catch(Throwable t)
		{
			System.out.println(t);
		}
			
		return res;
	}

}