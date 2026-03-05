package com.demo;

import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.XmlParser;

public class ParseXML {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String res ="<XML><MessageType>1210</MessageType><ProcCode>400003</ProcCode><ActCode MXL=\"19\" MNL=\"19\" DT=\"numeric\" PL=\"\" LSP=\"0\" IND=\"2\" PRE=\"mandatory\" DEFAULT=\"0\">954</ActCode><HEADER/><CustID MXL=\"19\" MNL=\"19\" DT=\"numeric\" PL=\"\" LSP=\"0\" IND=\"2\" PRE=\"mandatory\" DEFAULT=\"0\"/><AuthNum MXL=\"12\" MNL=\"12\" DT=\"alphabetnumericspaces\" PL=\"\" LSP=\"0\" IND=\"11\" PRE=\"mandatory\" DEFAULT=\"0\"/><LocalTxnDtTime MXL=\"14\" MNL=\"14\" DT=\"numeric\" PL=\"\" LSP=\"0\" IND=\"12\" PRE=\"mandatory\" DEFAULT=\"0\"/><CaptureDt MXL=\"8\" MNL=\"8\" DT=\"numeric\" PL=\"\" LSP=\"0\" IND=\"17\" PRE=\"mandatory\" DEFAULT=\"0\"/><AcqInstIdenCode MXL=\"11\" MNL=\"1\" DT=\"numeric\" PL=\"\" LSP=\"2\" IND=\"32\" PRE=\"mandatory\" DEFAULT=\"0\"/><INR MXL=\"3\" MNL=\"3\" DT=\"alphabetnumericspaces\" PL=\"\" LSP=\"0\" IND=\"49\" PRE=\"mandatory\" DEFAULT=\" \"/><DeliveryChannelCtrlID MXL=\"3\" MNL=\"3\" DT=\"alphabetnumericspaces\" PL=\"\" LSP=\"0\" IND=\"123\" PRE=\"mandatory\" DEFAULT=\" \"/></XML>";
		
		String resStatus = "" , emailCustId = "" , mobileCustId = "" ;		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		
		if(null != res && !"".equals(res))
		{
			try 
			{
				parsedResponse = convertXMLToHashMap(res, "IUK","CDCI_INT");
			} 
			catch (Throwable t) 
			{
				t.printStackTrace();
				//Logger.log("Error while parsing iCore_Dedupe response", "API_Integrations.java", "iCoreDedupe_Integrations", t, Logger.CRITICAL, groupId);
			}
		}
		
		System.out.println("parsedResponse :"+parsedResponse);
		
		//Logger.log("parsedResponse iCore_Dedupe : " +parsedResponse  + " length :"+parsedResponse.size() , "API_Integrations.java", "iCoreDedupe_Integrations", null, Logger.INFO,groupId);
		String actCode = "", ledgerBal = "", availBal = "", fundsClr = "", ffdBal = "", usrDefBal = "", currency = "";
		
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			actCode = parsedResponse.get("ActCode") == null ? ""  : parsedResponse.get("ActCode").trim();
			ledgerBal = parsedResponse.get("LedgerBalance") == null ? ""  : parsedResponse.get("LedgerBalance").trim();
			availBal = parsedResponse.get("AvailableBalance")== null ? ""  : parsedResponse.get("AvailableBalance").trim();
			fundsClr = parsedResponse.get("FundsInClearing") == null ? ""  : parsedResponse.get("FundsInClearing").trim();
			ffdBal = parsedResponse.get("FFDBalance") == null ? ""  : parsedResponse.get("FFDBalance").trim();
			usrDefBal =  parsedResponse.get("UserDefinedBalance") == null ? ""  : parsedResponse.get("UserDefinedBalance").trim();
			currency =  parsedResponse.get("Currency") == null ? ""  : parsedResponse.get("Currency").trim();
		}
		
		
		//System.out.println("actCode :" + actCode + " ledgerBal :"+ledgerBal  + " availBal :"+availBal + " fundsClr :"+fundsClr + " usrDefBal :"+ usrDefBal +" currency :"+currency);
		// parse response end
		
		RGUtil rg = new RGUtil();
		
		String strXMLVal = "";
		   
	    StringBuffer strFinalVal = new StringBuffer();
	    
	    String decodedData = "{\"Authentication\": {\"Type\":\"OnDemand\",\"UserId\":\"ICICIxUAT\",\"Password\":\"Upass@IC20\"},\"RequestInfo\": {\"ApplicationId\":755726,\"QueueName\":\"TUCAN_IDM_IDA_AGLib__IDAuthentication\",\"ExecutionMode\":2},\"Fields\":[{\"Key\":\"AnswerDetails\",\"Value\":\"<ExamDetails xmlns:xsd=\\\"http://www.w3.org/2001/XMLSchema\\\" xmlns:xsi=\\\"http://www.w3.org/2001/XMLSchema-instance\\\" Title=\\\"IDA\\\" Language=\\\"en-CA\\\" MatchKeyId=\\\"25950\\\" ErrorGeneratingQA=\\\"false\\\" TimeTakenToAnswer=\\\"\\\"><Questions><Question Id=\\\"d8bce41b-617b-4d19-9d22-8c729c5836be\\\" QuestionId=\\\"Q166\\\" Text=\\\"You have a credit card (with an account number ending in \"4570\") with which of the following financial institutions?\\\" Type=\\\"MultipleChoicesSingleAnswer\\\" IsDummy=\\\"0\\\" IsQuestionTextHasListTypeDataElement=\\\"false\\\" ListAnswerIndex=\\\"0\\\" ExpirationTime=\\\"01:00\\\" TimeTakenToAnswer=\\\"01:00\\\"><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">ALBERTA TREASURY BRANCHES</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">ALL TRANS CREDIT UNION LTD.</Answer><Answer IsSelected=\\\"true\\\" CorrectAnswer=\\\"true\\\">BANK OF MONTREAL M/C</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">DUNDALK DISTRICT CR. UN. LTD.</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">MORDEN CREDIT UNION</Answer></Question><Question Id=\\\"bdd38bed-4834-45c2-bbec-6f67f1b16efb\\\" QuestionId=\\\"Q2035\\\" Text=\\\"From the following list, select your previous address\\\" Type=\\\"MultipleChoicesSingleAnswer\\\" IsDummy=\\\"0\\\" IsQuestionTextHasListTypeDataElement=\\\"false\\\" ListAnswerIndex=\\\"0\\\" ExpirationTime=\\\"01:00\\\" TimeTakenToAnswer=\\\"01:00\\\"><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">11 WOODS</Answer><Answer IsSelected=\\\"true\\\" CorrectAnswer=\\\"true\\\">28 MAIN</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">33 HORNELL</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">603 GERTRUDE</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">NONE OF THE ABOVE</Answer></Question><Question Id=\\\"dd5aee91-6c72-4b9f-b5c8-76ed3ffc9680\\\" QuestionId=\\\"Q171\\\" Text=\\\"Select the province or territory in which your Social Insurance Number was issued.\\\" Type=\\\"MultipleChoicesSingleAnswer\\\" IsDummy=\\\"0\\\" IsQuestionTextHasListTypeDataElement=\\\"false\\\" ListAnswerIndex=\\\"0\\\" ExpirationTime=\\\"01:00\\\" TimeTakenToAnswer=\\\"01:00\\\"><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"true\\\">BRITISH COLUMBIA, NORTH WEST TERRITORIES, NUNAVUT, OR YUKON</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">NEW BRUNSWICK, NEWFOUNDLAND, NOVA SCOTIA, OR PRINCE EDWARD ISLAND</Answer><Answer IsSelected=\\\"true\\\" CorrectAnswer=\\\"false\\\">ONTARIO</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">QUEBEC</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">NONE OF THE ABOVE</Answer></Question></Questions></ExamDetails>\"}]}";
	   
	    try
	    {
	        if(!decodedData.equals(""))
	        {
	        	decodedData.replaceAll("\"", "\\\"");
	           
	            int examDetailsIndex = decodedData.indexOf("<ExamDetails");
	           
	            String strExamDetailStartData = decodedData.substring(0, examDetailsIndex);
	           
	            //int lastIndex = answerRequest.indexOf("</ExamDetails>");
	            //System.out.println("lastIndex:"+lastIndex);
	            int examDetailsLastIndexPos = decodedData.indexOf("</ExamDetails>")+14;
	           
	            String strExamDetailsLastData = decodedData.substring(examDetailsLastIndexPos);
	          
	            strXMLVal = decodedData.substring(examDetailsIndex, examDetailsLastIndexPos);
	           
	            strXMLVal = strXMLVal.replaceAll("\"","\\\"");
	            strXMLVal = strXMLVal.replaceAll("\\\\\"","||");
	            strXMLVal = strXMLVal.replaceAll("\\\"","&quot;");
	            strXMLVal = strXMLVal.replaceAll("\\|\\|", "\\\\\"");
	           
	            strFinalVal.append(strExamDetailStartData).append(strXMLVal).append(strExamDetailsLastData);
	           System.out.println("Final Updated:"+strFinalVal.toString());
	        }
	       
	    } catch (Exception e) {
	        // TODO: handle exception
	        e.printStackTrace();
	    }
	   
		
		//System.out.println(RGUtil.convertDateFormat("datetime,2021-05-22,120"));
		

	}

	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	
        	//Logger.log("tagName : " + tagName +  " actual Response  : " + xmlString  , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	//Logger.log("xmlMap : " + xmlMap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		if("CDCI_BAL_INQ".equals(tagName))
				{	
            		HashMap<String,Object> xml =  (HashMap<String,Object>)xmlMap.get("XML");
            		
            		HashMap<String,Object> actCode =  (HashMap<String,Object>)xml.get("ActCode");
            		
            		String actCodeVal = (String)actCode.get("<<value>>");
            		
            		respMap.put("ActCode", actCodeVal);
            		
            		HashMap<String,Object> addnDataPvt48 =  (HashMap<String,Object>)xml.get("AddnDataPvt48");
            		
            		System.out.println("AddnDataPvt48 :"+addnDataPvt48);
            		
            		HashMap<String,Object> actBalance =  (HashMap<String,Object>)addnDataPvt48.get("ActBalance");
            		
            		System.out.println("actBalance :"+actBalance);
            		
            		HashMap<String,Object> ledgerBal =  (HashMap<String,Object>)actBalance.get("LedgerBalance");
            		
            		System.out.println("ledgerBal :"+ledgerBal);
            		
            		String ledgerBalVal = (String)ledgerBal.get("<<value>>");
            		
            		respMap.put("LedgerBalance", ledgerBalVal);
            		
            		HashMap<String,Object> availBal =  (HashMap<String,Object>)actBalance.get("AvailableBalance");
            		
            		String availBalVal = (String)availBal.get("<<value>>");
            		
            		respMap.put("AvailableBalance", availBalVal);
            		
            		HashMap<String,Object> fundsInClearing =  (HashMap<String,Object>)actBalance.get("FundsInClearing");
            		
            		String fundsClearingVal = (String)fundsInClearing.get("<<value>>");
            		
            		respMap.put("FundsInClearing", fundsClearingVal);
            		
            		HashMap<String,Object> fFDBal =  (HashMap<String,Object>)actBalance.get("FFDBalance");
            		
            		String fFDBalVal = (String)fFDBal.get("<<value>>");
            		
            		respMap.put("FFDBalance", fFDBalVal);
            		
            		HashMap<String,Object> userDefinedBal =  (HashMap<String,Object>)actBalance.get("UserDefinedBalance");
            		
            		String userDefinedBalVal = (String)userDefinedBal.get("<<value>>");
            		
            		respMap.put("UserDefinedBalance", userDefinedBalVal);
            		
            		HashMap<String,Object> currency =  (HashMap<String,Object>)actBalance.get("Currency");
            		
            		String curVal = (String)currency.get("<<value>>");
            		
            		respMap.put("Currency", curVal);
				}
        		else if("CDCI_INT".equals(tagName))
        		{
        			try
        			{
        			HashMap<String,Object> xml =  (HashMap<String,Object>)xmlMap.get("XML");
	        		
					String Reason = xml.get("Reason") == null ? "" : (String)xml.get("Reason");
					
					System.out.println("xml :"+xml);
	        		
	        		if(!"".equals(Reason))
	        		{
	        			String actCodeVal = (String)xml.get("ActCode");
		        	
	        			respMap.put("ActCode", actCodeVal);
	        		
	        			respMap.put("Reason", Reason);
	        		}
	        		else
	        		{
	        			Object obj = xml.get("ActCode");

	                    if(null != obj && obj instanceof HashMap)
	                    {
	                    	HashMap<String,Object> actCode =  (HashMap<String,Object>)xml.get("ActCode");
		            		
		            		String actCodeVal = (String)actCode.get("<<value>>");
		            		
		            		respMap.put("ActCode", actCodeVal);
	                    }
	                    else if(null != obj && obj instanceof String)
	                    {
	                    	String actCode = (String)xml.get("ActCode");
	                    	
	                    	respMap.put("ActCode", actCode);
	                    }
	        		}
        			
	        		if(xml.containsKey("AddnDataPvt48"))
	        		{
		        		HashMap<String,Object> addnDataPvt48 =  (HashMap<String,Object>)xml.get("AddnDataPvt48");
		        		
		        		//System.out.println("addnDataPvt48 :"+addnDataPvt48);
		        		
		        		HashMap<String,Object> ledgerBal =  (HashMap<String,Object>)addnDataPvt48.get("LedgerBalSrc");
		        		
		        		//System.out.println("ledgerBal :"+ledgerBal);
		        		
		        		String ledgerBalVal = (String)ledgerBal.get("<<value>>");
		        		
		        		respMap.put("LedgerBalance", ledgerBalVal);
		        		
		        		HashMap<String,Object> availBal =  (HashMap<String,Object>)addnDataPvt48.get("AvailBal");
		        		
		        		String availBalVal = (String)availBal.get("<<value>>");
		        		
		        		respMap.put("AvailableBalance", availBalVal);
		        		
		        		HashMap<String,Object> floatBal =  (HashMap<String,Object>)addnDataPvt48.get("FloatBal");
		        		
		        		String floatBalVal = (String)floatBal.get("<<value>>");
		        		
		        		respMap.put("FloatBal", floatBalVal);
		        		
		        		HashMap<String,Object> userDefinedBal =  (HashMap<String,Object>)addnDataPvt48.get("UsrDefBal");
		        		
		        		String userDefinedBalVal = (String)userDefinedBal.get("<<value>>");
		        		
		        		respMap.put("UsrDefBal", userDefinedBalVal);
		        		
		        		HashMap<String,Object> FFDBalBal =  (HashMap<String,Object>)addnDataPvt48.get("FFDBal");
		        		
		        		String FFDBalVal = (String)FFDBalBal.get("<<value>>");
		        		
		        		respMap.put("FFDBal", FFDBalVal);
		        		
		        		HashMap<String,Object> currency =  (HashMap<String,Object>)addnDataPvt48.get("BalanceCurrencyCode");
		        		
		        		String curVal = (String)currency.get("<<value>>");
		        		
		        		respMap.put("BalanceCurrencyCode", curVal);
		        		
		        		HashMap<String,Object> AddnDataPvt125 =  (HashMap<String,Object>)xml.get("AddnDataPvt125");
		        		
		        		String AddnDataPvt125Val = (String)AddnDataPvt125.get("<<value>>");
		        		
		        		respMap.put("AddnDataPvt125", AddnDataPvt125Val);
	        		}
        			}
        			catch (Exception e) {
						// TODO: handle exception
        				e.printStackTrace();
					}
		        		
        		}
        		else
        		{
        			Logger.log("Else tagName : " + tagName, "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);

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
			//Logger.log("Error in convertXMLToHashMap for : tagName : " + tagName + " : queryString : " +xmlString+":", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
		}

        return respMap;
    }
}
