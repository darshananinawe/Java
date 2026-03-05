package com.demo;

import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.XmlParser;

public class expParse {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		HashMap<String, String> resultHM = new HashMap<String, String>();
		String res = "<Experian>\r\n" + 
				"		    <DecisionHeader>\r\n" + 
				"		        <UniqueReferenceNo>240197466994</UniqueReferenceNo>\r\n" + 
				"		        <AuthenticationDecision>Authenticated</AuthenticationDecision>\r\n" + 
				"		        <AuthenticationText>The applicant has been authenticated to your required minimum level based on the rules implemented in the selected query.</AuthenticationText>\r\n" + 
				"		        <RuleTriggered>A1</RuleTriggered>\r\n" + 
				"		    </DecisionHeader>\r\n" + 
				"		    <AuthenticationIndex>60</AuthenticationIndex>\r\n" + 
				"		    <EIAResults>\r\n" + 
				"		        <IDandLocDataAtCL>\r\n" + 
				"		            <NumPrimDataItems>16</NumPrimDataItems>\r\n" + 
				"		            <NumPrimDataSources>13</NumPrimDataSources>\r\n" + 
				"		            <StartDateOldestPrim>2001-11</StartDateOldestPrim>\r\n" + 
				"		            <NumPrimDataCategories>6</NumPrimDataCategories>\r\n" + 
				"		            <NumSecDataItems>1</NumSecDataItems>\r\n" + 
				"		            <NumSecDataSources>1</NumSecDataSources>\r\n" + 
				"		            <StartDateOldestSec>2023-4</StartDateOldestSec>\r\n" + 
				"		            <NumSecDataCategories>1</NumSecDataCategories>\r\n" + 
				"		            <CategoryData>\r\n" + 
				"		                <CategoryType>Primary</CategoryType>\r\n" + 
				"		                <CategoryText>Unsecured Loan                          </CategoryText>\r\n" + 
				"		                <NumCatDataSources>1</NumCatDataSources>\r\n" + 
				"		                <NumCatDataItems>1</NumCatDataItems>\r\n" + 
				"		                <StartDateOldestCat>201701</StartDateOldestCat>\r\n" + 
				"		            </CategoryData>\r\n" + 
				"		            <CategoryData>\r\n" + 
				"		                <CategoryType>Primary</CategoryType>\r\n" + 
				"		                <CategoryText>Current Accounts                        </CategoryText>\r\n" + 
				"		                <NumCatDataSources>2</NumCatDataSources>\r\n" + 
				"		                <NumCatDataItems>3</NumCatDataItems>\r\n" + 
				"		                <StartDateOldestCat>200111</StartDateOldestCat>\r\n" + 
				"		            </CategoryData>\r\n" + 
				"		            <CategoryData>\r\n" + 
				"		                <CategoryType>Primary</CategoryType>\r\n" + 
				"		                <CategoryText>Mortgage                                </CategoryText>\r\n" + 
				"		                <NumCatDataSources>3</NumCatDataSources>\r\n" + 
				"		                <NumCatDataItems>3</NumCatDataItems>\r\n" + 
				"		                <StartDateOldestCat>200601</StartDateOldestCat>\r\n" + 
				"		            </CategoryData>\r\n" + 
				"		            <CategoryData>\r\n" + 
				"		                <CategoryType>Primary</CategoryType>\r\n" + 
				"		                <CategoryText>Utilities                               </CategoryText>\r\n" + 
				"		                <NumCatDataSources>1</NumCatDataSources>\r\n" + 
				"		                <NumCatDataItems>1</NumCatDataItems>\r\n" + 
				"		                <StartDateOldestCat>200607</StartDateOldestCat>\r\n" + 
				"		            </CategoryData>\r\n" + 
				"		            <CategoryData>\r\n" + 
				"		                <CategoryType>Primary</CategoryType>\r\n" + 
				"		                <CategoryText>Credit/Store Cards                      </CategoryText>\r\n" + 
				"		                <NumCatDataSources>4</NumCatDataSources>\r\n" + 
				"		                <NumCatDataItems>6</NumCatDataItems>\r\n" + 
				"		                <StartDateOldestCat>200505</StartDateOldestCat>\r\n" + 
				"		            </CategoryData>\r\n" + 
				"		            <CategoryData>\r\n" + 
				"		                <CategoryType>Primary</CategoryType>\r\n" + 
				"		                <CategoryText>Media Services & Communications         </CategoryText>\r\n" + 
				"		                <NumCatDataSources>2</NumCatDataSources>\r\n" + 
				"		                <NumCatDataItems>2</NumCatDataItems>\r\n" + 
				"		                <StartDateOldestCat>201511</StartDateOldestCat>\r\n" + 
				"		            </CategoryData>\r\n" + 
				"		            <CategoryData>\r\n" + 
				"		                <CategoryType>Secondary</CategoryType>\r\n" + 
				"		                <CategoryText>CAPS/ECAPS                              </CategoryText>\r\n" + 
				"		                <NumCatDataSources>1</NumCatDataSources>\r\n" + 
				"		                <NumCatDataItems>1</NumCatDataItems>\r\n" + 
				"		                <StartDateOldestCat>202304</StartDateOldestCat>\r\n" + 
				"		            </CategoryData>\r\n" + 
				"		        </IDandLocDataAtCL>\r\n" + 
				"		        <LocDataOnlyAtCLoc>\r\n" + 
				"		            <NumPrimDataItems>9</NumPrimDataItems>\r\n" + 
				"		            <NumPrimDataSources>1</NumPrimDataSources>\r\n" + 
				"		            <StartDateOldestPrim>2006-7</StartDateOldestPrim>\r\n" + 
				"		            <NumSecDataItems>1</NumSecDataItems>\r\n" + 
				"		            <NumSecDataSources>1</NumSecDataSources>\r\n" + 
				"		        </LocDataOnlyAtCLoc>\r\n" + 
				"		        <IDandLocDataAtPL>\r\n" + 
				"		            <NumPrimDataItems>0</NumPrimDataItems>\r\n" + 
				"		            <NumPrimDataSources>0</NumPrimDataSources>\r\n" + 
				"		            <NumPrimDataCategories>0</NumPrimDataCategories>\r\n" + 
				"		            <NumSecDataItems>0</NumSecDataItems>\r\n" + 
				"		            <NumSecDataSources>0</NumSecDataSources>\r\n" + 
				"		            <NumSecDataCategories>0</NumSecDataCategories>\r\n" + 
				"		        </IDandLocDataAtPL>\r\n" + 
				"		        <LocDataOnlyAtPLoc>\r\n" + 
				"		            <NumPrimDataItems>0</NumPrimDataItems>\r\n" + 
				"		            <NumPrimDataSources>0</NumPrimDataSources>\r\n" + 
				"		            <NumSecDataItems>0</NumSecDataItems>\r\n" + 
				"		            <NumSecDataSources>0</NumSecDataSources>\r\n" + 
				"		        </LocDataOnlyAtPLoc>\r\n" + 
				"		        <DataMatchCounts>\r\n" + 
				"		            <NumAgeMatchesToPrimSource>16</NumAgeMatchesToPrimSource>\r\n" + 
				"		            <NumAgeMatchToSecSource>1</NumAgeMatchToSecSource>\r\n" + 
				"		            <NumTimeAtCLMtchPrimSource>0</NumTimeAtCLMtchPrimSource>\r\n" + 
				"		            <NumTimeAtCLMatchSecSource>0</NumTimeAtCLMatchSecSource>\r\n" + 
				"		        </DataMatchCounts>\r\n" + 
				"		        <ReturnedHRPCount>0</ReturnedHRPCount>\r\n" + 
				"		        <Velocity/>\r\n" + 
				"		    </EIAResults>\r\n" + 
				"		</Experian>";
		
		try {
			res = res.replaceAll("&", "and");
			//resultHM = convertXMLToHashMap(res, "IUK","Experian");
			res = "<XML>\r\n"
					+ "<MessageType>1210</MessageType>\r\n"
					+ "<ProcCode>EOTP001</ProcCode>\r\n"
					+ "<ActCode>000</ActCode>\r\n"
					+ "<REQUEST>\r\n"
					+ "<ACTCODE>000</ACTCODE>\r\n"
					+ "<CHANNEL>2</CHANNEL>\r\n"
					+ "<APPLICATION_NAME>286</APPLICATION_NAME>\r\n"
					+ "<FIELD1>20250811190549</FIELD1>\r\n"
					+ "<FIELD2>NA</FIELD2>\r\n"
					+ "<FIELD3>NA</FIELD3>\r\n"
					+ "<AMOUNT>0.0</AMOUNT>\r\n"
					+ "<TRANSACTION_CODE>349</TRANSACTION_CODE>\r\n"
					+ "<VALIDITY>0</VALIDITY>\r\n"
					+ "<DELIVERY_MODE>ISD_SMS</DELIVERY_MODE>\r\n"
					+ "<DELIVERY_ADDRESS>9538775501080</DELIVERY_ADDRESS>\r\n"
					+ "<MANAGED_BY/>\r\n"
					+ "<ACTION>C</ACTION>\r\n"
					+ "<OTP>*******<OTP>\r\n"
					+ "<VALIDITY_GIVEN>11/08/2025 07:10:50 PM</VALIDITY_GIVEN>\r\n"
					+ "</REQUEST>\r\n"
					+ " \r\n"
					+ "            </XML>\r\n"
					+ " ";
			resultHM = convertXMLToHashMap(res, "IUK","EOTP_NEW_REQ");
			System.out.println("resultHM :"+resultHM);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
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
    		if("Experian".equals(tagName))
     		{
     			HashMap<String,Object> experian =  (HashMap<String,Object>)xmlMap.get("Experian");
             	
         		HashMap<String,Object> decisionHeader =  (HashMap<String,Object>)experian.get("DecisionHeader");
         		
         		if(null != decisionHeader)
         		{
	            		for(Map.Entry<String,Object> m: decisionHeader.entrySet())
	            		{
	            			respMap.put(m.getKey(), (String)m.getValue());
	            		}
         		}
         		
         		String authenticationIndex = (String) experian.get("AuthenticationIndex");
         		
         		respMap.put("AuthenticationIndex", ""+authenticationIndex);
         		
         		HashMap<String,Object> eiaResults =  (HashMap<String,Object>)experian.get("EIAResults");
         		
         		if(null != eiaResults)
         		{
             		if(null != eiaResults)
             		{
             			String hrpCount = (String)eiaResults.get("ReturnedHRPCount");
                 		
                 		respMap.put("ReturnedHRPCount", hrpCount);  
                 		
                 		/*<ReturnedHRPCount>1</ReturnedHRPCount>
                 		<ReturnedHRP>
                 			<HighRiskPolRuleID>U155</HighRiskPolRuleID>
                 			<HighRiskPolRuleText>Applicant age match found, but supplied Date of Birth match not found</HighRiskPolRuleText>
                 		</ReturnedHRP>*/
             		}
             		
             		
             		HashMap<String,Object> pepSanctions =  (HashMap<String,Object>)eiaResults.get("PepSanctions");
             		
             		if(null != pepSanctions)
             		{
             			String pepSanctionCount = (String)pepSanctions.get("PepSanctionCount");
                 		
                 		respMap.put("PepSanctionCount", pepSanctionCount);
             		}                		
         		}            		
         		
         		HashMap<String,Object> eiaMessageBlock = (HashMap<String,Object>)experian.get("EIAMessageBlock");
         		
         		if(null != eiaMessageBlock)
         		{
         			for(Map.Entry<String,Object> m: eiaMessageBlock.entrySet())
             		{
         				respMap.put(m.getKey(), (String)m.getValue());
             		}
         		}
         		
         		HashMap<String,Object> exceptionBlock =  (HashMap<String,Object>)experian.get("Exception");
         		
         		if(null != exceptionBlock)
         		{
	            		for(Map.Entry<String,Object> m: exceptionBlock.entrySet())
	            		{
	            			respMap.put(m.getKey().toLowerCase(), (String)m.getValue());
	            		}
         		}
         	
         	}
    		else if("EOTP_NEW_REQ".equals(tagName)) //EOTP NEW RESPONSE
    		{
    			HashMap<String,Object> XMLTag =  (HashMap<String,Object>)xmlMap.get("XML");
    			HashMap<String,Object> REQUEST =  (HashMap<String,Object>)XMLTag.get("REQUEST");
    			
    			for(Map.Entry<String,Object> m: REQUEST.entrySet())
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
