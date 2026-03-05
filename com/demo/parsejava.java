package com.demo;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.XmlParser;

public class parsejava {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String decodedData = "";
		String line = null;
		try
        {
            /* FileReader reads text files in the default encoding */
            FileReader fileReader = new FileReader("E:\\turesfile.txt");

            /* always wrap the FileReader in BufferedReader */
            BufferedReader bufferedReader = new BufferedReader(fileReader);

            while((line = bufferedReader.readLine()) != null)
            {
                //System.out.println("line:"+line);
            	decodedData = line;
            }

            /* always close the file after use */
            bufferedReader.close();
        }
        catch(IOException ex)
        {
            System.out.println("Error reading file named ");
        } 
		
		System.err.println("decodedData :"+decodedData);
		
		decodedData = decodedData.replace("\\", "");
        //Remove single quote from string
		decodedData = decodedData.replaceAll("\'","");

		 //Remove single quote from string
		//decodedData = decodedData.replaceAll("&quot;","\\\"");
		
		//String finalString = decodedData.toString().replace("\"", "\\\"").replace("'", "");
		String finalString = decodedData.toString().replace("\"", "\\\"").replace("'", "");

		System.out.println("decodedData 2 :"+finalString);
		
		HashMap<String, String> resultHM = new HashMap<String, String>();
		String res = "<Experian>\r\n" + 
				"    <DecisionHeader>\r\n" + 
				"        <UniqueReferenceNo>240197466994</UniqueReferenceNo>\r\n" + 
				"        <AuthenticationDecision>Authenticated</AuthenticationDecision>\r\n" + 
				"        <AuthenticationText>The applicant has been authenticated to your required minimum level based on the rules implemented in the selected query.</AuthenticationText>\r\n" + 
				"        <RuleTriggered>A1</RuleTriggered>\r\n" + 
				"    </DecisionHeader>\r\n" + 
				"    <AuthenticationIndex>60</AuthenticationIndex>\r\n" + 
				"    <EIAResults>\r\n" + 
				"        <IDandLocDataAtCL>\r\n" + 
				"            <NumPrimDataItems>16</NumPrimDataItems>\r\n" + 
				"            <NumPrimDataSources>13</NumPrimDataSources>\r\n" + 
				"            <StartDateOldestPrim>2001-11</StartDateOldestPrim>\r\n" + 
				"            <NumPrimDataCategories>6</NumPrimDataCategories>\r\n" + 
				"            <NumSecDataItems>1</NumSecDataItems>\r\n" + 
				"            <NumSecDataSources>1</NumSecDataSources>\r\n" + 
				"            <StartDateOldestSec>2023-4</StartDateOldestSec>\r\n" + 
				"            <NumSecDataCategories>1</NumSecDataCategories>\r\n" + 
				"            <CategoryData>\r\n" + 
				"                <CategoryType>Primary</CategoryType>\r\n" + 
				"                <CategoryText>Unsecured Loan                          </CategoryText>\r\n" + 
				"                <NumCatDataSources>1</NumCatDataSources>\r\n" + 
				"                <NumCatDataItems>1</NumCatDataItems>\r\n" + 
				"                <StartDateOldestCat>201701</StartDateOldestCat>\r\n" + 
				"            </CategoryData>\r\n" + 
				"            <CategoryData>\r\n" + 
				"                <CategoryType>Primary</CategoryType>\r\n" + 
				"                <CategoryText>Current Accounts                        </CategoryText>\r\n" + 
				"                <NumCatDataSources>2</NumCatDataSources>\r\n" + 
				"                <NumCatDataItems>3</NumCatDataItems>\r\n" + 
				"                <StartDateOldestCat>200111</StartDateOldestCat>\r\n" + 
				"            </CategoryData>\r\n" + 
				"            <CategoryData>\r\n" + 
				"                <CategoryType>Primary</CategoryType>\r\n" + 
				"                <CategoryText>Mortgage                                </CategoryText>\r\n" + 
				"                <NumCatDataSources>3</NumCatDataSources>\r\n" + 
				"                <NumCatDataItems>3</NumCatDataItems>\r\n" + 
				"                <StartDateOldestCat>200601</StartDateOldestCat>\r\n" + 
				"            </CategoryData>\r\n" + 
				"            <CategoryData>\r\n" + 
				"                <CategoryType>Primary</CategoryType>\r\n" + 
				"                <CategoryText>Utilities                               </CategoryText>\r\n" + 
				"                <NumCatDataSources>1</NumCatDataSources>\r\n" + 
				"                <NumCatDataItems>1</NumCatDataItems>\r\n" + 
				"                <StartDateOldestCat>200607</StartDateOldestCat>\r\n" + 
				"            </CategoryData>\r\n" + 
				"            <CategoryData>\r\n" + 
				"                <CategoryType>Primary</CategoryType>\r\n" + 
				"                <CategoryText>Credit/Store Cards                      </CategoryText>\r\n" + 
				"                <NumCatDataSources>4</NumCatDataSources>\r\n" + 
				"                <NumCatDataItems>6</NumCatDataItems>\r\n" + 
				"                <StartDateOldestCat>200505</StartDateOldestCat>\r\n" + 
				"            </CategoryData>\r\n" + 
				"            <CategoryData>\r\n" + 
				"                <CategoryType>Primary</CategoryType>\r\n" + 
				"                <CategoryText>Media Services & Communications         </CategoryText>\r\n" + 
				"                <NumCatDataSources>2</NumCatDataSources>\r\n" + 
				"                <NumCatDataItems>2</NumCatDataItems>\r\n" + 
				"                <StartDateOldestCat>201511</StartDateOldestCat>\r\n" + 
				"            </CategoryData>\r\n" + 
				"            <CategoryData>\r\n" + 
				"                <CategoryType>Secondary</CategoryType>\r\n" + 
				"                <CategoryText>CAPS/ECAPS                              </CategoryText>\r\n" + 
				"                <NumCatDataSources>1</NumCatDataSources>\r\n" + 
				"                <NumCatDataItems>1</NumCatDataItems>\r\n" + 
				"                <StartDateOldestCat>202304</StartDateOldestCat>\r\n" + 
				"            </CategoryData>\r\n" + 
				"        </IDandLocDataAtCL>\r\n" + 
				"        <LocDataOnlyAtCLoc>\r\n" + 
				"            <NumPrimDataItems>9</NumPrimDataItems>\r\n" + 
				"            <NumPrimDataSources>1</NumPrimDataSources>\r\n" + 
				"            <StartDateOldestPrim>2006-7</StartDateOldestPrim>\r\n" + 
				"            <NumSecDataItems>1</NumSecDataItems>\r\n" + 
				"            <NumSecDataSources>1</NumSecDataSources>\r\n" + 
				"        </LocDataOnlyAtCLoc>\r\n" + 
				"        <IDandLocDataAtPL>\r\n" + 
				"            <NumPrimDataItems>0</NumPrimDataItems>\r\n" + 
				"            <NumPrimDataSources>0</NumPrimDataSources>\r\n" + 
				"            <NumPrimDataCategories>0</NumPrimDataCategories>\r\n" + 
				"            <NumSecDataItems>0</NumSecDataItems>\r\n" + 
				"            <NumSecDataSources>0</NumSecDataSources>\r\n" + 
				"            <NumSecDataCategories>0</NumSecDataCategories>\r\n" + 
				"        </IDandLocDataAtPL>\r\n" + 
				"        <LocDataOnlyAtPLoc>\r\n" + 
				"            <NumPrimDataItems>0</NumPrimDataItems>\r\n" + 
				"            <NumPrimDataSources>0</NumPrimDataSources>\r\n" + 
				"            <NumSecDataItems>0</NumSecDataItems>\r\n" + 
				"            <NumSecDataSources>0</NumSecDataSources>\r\n" + 
				"        </LocDataOnlyAtPLoc>\r\n" + 
				"        <DataMatchCounts>\r\n" + 
				"            <NumAgeMatchesToPrimSource>16</NumAgeMatchesToPrimSource>\r\n" + 
				"            <NumAgeMatchToSecSource>1</NumAgeMatchToSecSource>\r\n" + 
				"            <NumTimeAtCLMtchPrimSource>0</NumTimeAtCLMtchPrimSource>\r\n" + 
				"            <NumTimeAtCLMatchSecSource>0</NumTimeAtCLMatchSecSource>\r\n" + 
				"        </DataMatchCounts>\r\n" + 
				"        <ReturnedHRPCount>0</ReturnedHRPCount>\r\n" + 
				"        <Velocity/>\r\n" + 
				"    </EIAResults>\r\n" + 
				"</Experian>";
		
		try {
			resultHM = convertXMLToHashMap(res, "IUK","Experian");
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
             		
             		HashMap<String,Object> eiaResultsBlock =  (HashMap<String,Object>)experian.get("EIAResultBlock");
             		
             		if(null != eiaResultsBlock)
             		{
             			String authenticationIndex = (String)eiaResultsBlock.get("AuthenticationIndex");
                 		
                 		respMap.put("AuthenticationIndex", authenticationIndex);
                 		
                 		HashMap<String,Object> eiaResults =  (HashMap<String,Object>)eiaResultsBlock.get("EIAResults");
                 		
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
                 		
                 		
                 		HashMap<String,Object> pepSanctions =  (HashMap<String,Object>)eiaResultsBlock.get("PepSanctions");
                 		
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


