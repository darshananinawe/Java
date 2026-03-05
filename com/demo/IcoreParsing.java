
package com.demo;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.XmlParser;

public class IcoreParsing {

	public static void main(String[] args) {
		String pagenumber = "0",passportNumber= "",passportExpireDate= "",nationality= "";
		while ("LP" == (pagenumber))
		{
			pagenumber = "2";
			
			System.out.println("my parsing code");
		}
		
		System.out.println(pagenumber +"pagenumber");
		// TODO Auto-generated method stub
		
		BigDecimal exRate = new BigDecimal("101.1300" == null ? "0.0" : "101.1300").setScale(2, 2);
		
		//System.out.println("exRate :"+exRate);
		String idNumber 		= "";
		String issueDate 		= "";
		String trafficCodeNo 	= "";
		String birthYear 		= "";

		
		String res = "<XML><MessageType DEFAULT=\"1210\" DT=\"numeric\" LSP=\"0\" MNL=\"4\" MXL=\"4\" PL=\"4\" PRE=\"mandatory\">1210</MessageType><ProcCode DEFAULT=\"370003\" DT=\"numeric\" IND=\"3\" LSP=\"0\" MNL=\"6\" MXL=\"6\" PL=\"6\" PRE=\"mandatory\">370003</ProcCode><TxnAmt DT=\"numeric\" IND=\"4\" LSP=\"0\" MNL=\"16\" MXL=\"16\" PL=\"16\" PRE=\"mandatory\">0000000000000000</TxnAmt><STAN DT=\"numeric\" IND=\"11\" LSP=\"0\" MNL=\"12\" MXL=\"12\" PL=\"12\" PRE=\"mandatory\">000000000100</STAN><LocalTxnDtTime DT=\"numeric\" IND=\"12\" LSP=\"0\" MNL=\"14\" MXL=\"14\" PL=\"14\" PRE=\"mandatory\">20240416121527</LocalTxnDtTime><CaptureDt DT=\"numeric\" IND=\"17\" LSP=\"0\" MNL=\"8\" MXL=\"8\" PL=\"8\" PRE=\"mandatory\">20240416</CaptureDt><AcqInstIdenCode DT=\"numeric\" IND=\"32\" LSP=\"2\" MNL=\"1\" MXL=\"11\" PL=\"6\" PRE=\"mandatory\">504642</AcqInstIdenCode><Identification1 DT=\"alphabet\" IND=\"34\" LSP=\"2\" MNL=\"1\" MXL=\"28\" PL=\"6\" PRE=\"mandatory\">Pinver</Identification1><ActCode DT=\"numeric\" IND=\"39\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">000</ActCode><Identification2 DT=\"alphabet\" IND=\"41\" LSP=\"0\" MNL=\"16\" MXL=\"16\" PL=\"16\" PRE=\"mandatory\">MTI             </Identification2><PvtDataField48 DT=\"alphabetnumericspaces\" IND=\"48\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"\" PRE=\"optional\">+0000000000000000+0000000000000000+0000000000000000+0000000000000000+0000000000000000                 </PvtDataField48><Currency DT=\"alphabet\" IND=\"49\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">CAD</Currency><DeliveryChannelCtrlID DT=\"alphabet\" IND=\"123\" LSP=\"3\" MNL=\"1\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">MTI</DeliveryChannelCtrlID><PvtDataField125 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"\" PRE=\"optional\">0120960255473                       ALL101760944       SBA+0000000005045876CADA 8891    SV020DUMITRU HUMAA' SHAWANA                                                          SING 102493532       CAA+0000000000000000CADA 8891    CQ010DUMITRU HUMAA' SHAWANA                                                          SING 102493534       CAA+0000000000000000CADA 8891    CQ014DUMITRU HUMAA' SHAWANA                                                          SING 102493535       SBA+0000000000000000CADA 8884    SV020DUMITRU HUMAA' SHAWANA                                                          SING 102493536       SBA+0000000000000000CADA 8884    SV020DUMITRU HUMAA' SHAWANA                                                          SING 102493537       SBA+0000000000000000CADA 8884    SV020DUMITRU HUMAA' SHAWANA                                                          SING 102493539       CAA+0000000000000000CADA 8891    CQ010DUMITRU HUMAA' SHAWANA                                                  </PvtDataField125><PvtDataField126 DT=\"alphabetnumericspaces\" IND=\"126\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"\" PRE=\"optional\">        SING 102493541       TDA+0000000000000000CADA 8891    TP110DUMITRU HUMAA' SHAWANA                                                          SING 102493543       TDA+0000000000000000CADA 8884    PT111DUMITRU HUMAA' SHAWANA                                                          SING 102493544       TDA+0000000000000000CADA 8891    TP110DUMITRU HUMAA' SHAWANA                                                          SING 102493529       SBA+0000000000000000CADA 8884    SV020DUMITRU HUMAA' SHAWANA                                                          SING 102493530       SBA+0000000000000000CADA 8884    SV020DUMITRU HUMAA' SHAWANA                                                          SING 102493540       CAA+0000000000000000CADA 8891    CQ014DUMITRU HUMAA' SHAWANA                                                          SING 102493542       TDA+0000000000000000CADA 8891    TSG01DUMITRU HUMAA' SHAWANA                                                          SING 102493531    </PvtDataField126></XML>";
		
		String res1 = "<XML>     <MessageType DEFAULT=\"1210\" DT=\"numeric\" LSP=\"0\" MNL=\"4\" MXL=\"4\" PL=\"4\" PRE=\"mandatory\">1210</MessageType>     <ProcCode DEFAULT=\"370003\" DT=\"numeric\" IND=\"3\" LSP=\"0\" MNL=\"6\" MXL=\"6\" PL=\"6\" PRE=\"mandatory\">370003</ProcCode>     <TxnAmt DT=\"numeric\" IND=\"4\" LSP=\"0\" MNL=\"16\" MXL=\"16\" PL=\"16\" PRE=\"mandatory\">0000000000000000</TxnAmt>     <STAN DT=\"numeric\" IND=\"11\" LSP=\"0\" MNL=\"12\" MXL=\"12\" PL=\"12\" PRE=\"mandatory\">000000555073</STAN>     <LocalTxnDtTime DT=\"numeric\" IND=\"12\" LSP=\"0\" MNL=\"14\" MXL=\"14\" PL=\"14\" PRE=\"mandatory\">20250329051546</LocalTxnDtTime>     <CaptureDt DT=\"numeric\" IND=\"17\" LSP=\"0\" MNL=\"8\" MXL=\"8\" PL=\"8\" PRE=\"mandatory\">20250329</CaptureDt>     <AcqInstIdenCode DT=\"numeric\" IND=\"32\" LSP=\"2\" MNL=\"1\" MXL=\"11\" PL=\"6\" PRE=\"mandatory\">504642</AcqInstIdenCode>     <Identification1 DT=\"alphabet\" IND=\"34\" LSP=\"2\" MNL=\"1\" MXL=\"28\" PL=\"6\" PRE=\"mandatory\">Pinver</Identification1>     <ActCode DT=\"numeric\" IND=\"39\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">000</ActCode>     <Identification2 DT=\"alphabet\" IND=\"41\" LSP=\"0\" MNL=\"16\" MXL=\"16\" PL=\"16\" PRE=\"mandatory\">MTI             </Identification2>     <PvtDataField48 DT=\"alphabetnumericspaces\" IND=\"48\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"\" PRE=\"optional\">+0000000000000000+0000000000000000+0000000000000000+0000000000000000+0000000000000000                 </PvtDataField48>     <Currency DT=\"alphabet\" IND=\"49\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">CAD</Currency>     <DeliveryChannelCtrlID DT=\"alphabet\" IND=\"123\" LSP=\"3\" MNL=\"1\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">MTI</DeliveryChannelCtrlID>     <PvtDataField125 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"\" PRE=\"optional\">LP05960547469                       ALL102615031       SBA+0000000000000000CADA 8894    TSA01NILOY NATH                                                                      SING 102688625       CAA+0000000000120000CADA 8894    CQ014NILOY NATH                                                                      SING 102402779       CAA-0000000001428992CADA 8894    CQ014NILOY NATH                                                                      SING 102402778       SBA+0000000000000001CADA 8894    PS001NILOY NATH                                                                      SING 102615040       TDA+0000000001000000CADA 8894    TSG01NILOY NATH                                                                      SING </PvtDataField125>     <PvtDataField126 DT=\"alphabetnumericspaces\" IND=\"126\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"\" PRE=\"optional\"/> </XML>";
		res = "{\r\n" + 
				"    \"idNumber\": \""+idNumber+"\",\r\n" + 
				"    \"issueDate\": \""+idNumber+"\",\r\n" + 
				"    \"trafficCodeNo\": \""+trafficCodeNo+"\",\r\n" + 
				"    \"birthYear\": \""+birthYear+"\"\r\n" + 
				"}";
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		if(null != res && !"".equals(res))
		{
			String schemeCodes = "",accountNumbers ="" ,PvtDataField126 ="" ,PvtDataField125="",apiStatus ="",actCode ="", pageNumber = "";
			
			try 
			{
				//parsedResponse = convertXMLToHashMap(res, "ICA", "iCore_Profile_Inquiry");
				parsedResponse = convertXMLToHashMap(res1, "ICA", "iCore_Customer_Account_Inquiry");
			} 
			catch (Throwable t) 
			{
				t.printStackTrace();
				//System.out.println("Error while parsing iCore_Profile_Inquiry response", "API_Integrations.java", "iCore_ProfInq_Integrations", t, Logger.CRITICAL, groupId);
			}
			
			String PvtDataFields = "";
			if(null != parsedResponse && parsedResponse.size() > 0)
			{
				actCode = parsedResponse.get("ActCode")== null ? ""  : parsedResponse.get("ActCode");
				PvtDataField125 = parsedResponse.get("PvtDataField125")== null ? ""  : parsedResponse.get("PvtDataField125");
				PvtDataField126 = parsedResponse.get("PvtDataField126") == null ? ""  : parsedResponse.get("PvtDataField126");
			
				System.out.println("PvtDataField125 : " +PvtDataField125  + "\nPvtDataField126 :"+PvtDataField126);
				
				if(null != PvtDataField125 && !"".equals(PvtDataField125))
				{
					PvtDataFields = PvtDataFields + PvtDataField125;
				}
				
				if(null != PvtDataField126 && !"".equals(PvtDataField126))
				{
					PvtDataFields = PvtDataFields + PvtDataField126;
				}
			
				if(null != PvtDataFields && !"".equals(PvtDataFields))
				{
					String modifyPvtDataField125 = PvtDataFields.substring(39, PvtDataFields.length());
				       
			        pageNumber = PvtDataFields.substring(0,2);
			        String numberOfRecords = PvtDataFields.substring(2, 4);
			        String customerId = PvtDataFields.substring(4, 36);
			        String accountType = PvtDataFields.substring(36, 39);
			       
					System.out.println("final modifyPvtDataField125 : " +modifyPvtDataField125);

			        if(modifyPvtDataField125.length() > 0)
			        {
			        	accountNumbers = getAccountNumberDetails(modifyPvtDataField125,schemeCodes);
			        }     
				}
				
				System.out.println("accountNumbers iCore_Customer_Account_Inquiry : " +accountNumbers);

				ArrayList resResult = new ArrayList<>();
				resResult.add(accountNumbers);
				resResult.add(pageNumber);
				
				System.out.println("resResult :"+resResult);
				
			}
		}
		
		//System.out.println("parsedResponse iCore_Profile_Inquiry : " +parsedResponse  + " length :"+parsedResponse.size() , "API_Integrations.java", "iCore_ProfInq_Integrations", null, Logger.INFO,groupId);
		
		System.out.println("parsedResponse iCore_Profile_Inquiry : " +parsedResponse  + " length :"+parsedResponse.size() );
		
	}

	public static HashMap<String, String>  convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	
        	//System.out.println("tagName : " + tagName +  " actual Response  : " + xmlString  , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
        //	System.out.println("tagName : " + tagName +  " actual Response  : " + xmlString);
        	
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	//System.out.println("xmlMap : " + xmlMap.toString() , "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
        	System.out.println("xmlMap : " + xmlMap.toString() );
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		if("iCore_Profile_Inquiry".equals(tagName))
				{
					
        			HashMap<String,Object> envEnvelope =  (HashMap<String,Object>)xmlMap.get("S:Envelope");
    				
                	HashMap<String,Object> envBody =  (HashMap<String,Object>)envEnvelope.get("S:Body");
	    					
	    			HashMap<String,Object> execureServiceResponse =  (HashMap<String,Object>)envBody.get("ns0:executeServiceResponse");
	    			
	    			//HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");
	    			
	    			HashMap<String,Object> fiXML = null;
					
					Object obj = execureServiceResponse.get("executeServiceReturn");
					
					System.out.println("obj : " + obj);
                	
                	if(null != obj && obj instanceof HashMap)
                	{
   	    				HashMap<String,Object> executeServiceReturn =  (HashMap<String,Object>)execureServiceResponse.get("executeServiceReturn");

                    	//System.out.println(" executeServiceReturn  : " + executeServiceReturn  , "API_Integrations.java", "iCore_Profile_Inquiry", null, Logger.INFO, groupId);

                    	fiXML =  (HashMap<String,Object>)executeServiceReturn.get("FIXML");
   	    				
   	    				//System.out.println(" fiXML  : " + fiXML  , "API_Integrations.java", "iCore_Profile_Inquiry", null, Logger.INFO, groupId);
                	}
                	else if(null != obj && obj instanceof String)
                	{
                		String executeServiceReturn =  (String)execureServiceResponse.get("executeServiceReturn");
   	    				
                    	//System.out.println(" executeServiceReturn  : " + executeServiceReturn  , "API_Integrations.java", "iCore_KYCDateInquiry", null, Logger.INFO, groupId);
                    	
                    	HashMap<String, Object> xmlMap1 = new XmlParser().parseXML(executeServiceReturn);
                    	
                    	System.out.println("xmlMap : " + xmlMap1.toString());
   	    				
                    	fiXML =  (HashMap<String,Object>)xmlMap1.get("FIXML");
   	    				 
   	    				//System.out.println(" fiXML  : " + fiXML  , "API_Integrations.java", "iCore_Profile_Inquiry", null, Logger.INFO, groupId);
                	}
            		
	    			//HashMap<String,Object> fiXML =  (HashMap<String,Object>)executeServiceReturn.get("FIXML");
                	
                	System.out.println("fiXML : " + fiXML);
	    			
	    			HashMap<String,Object> header =  (HashMap<String,Object>)fiXML.get("Header");
	    			
	    			HashMap<String,Object> resHeader =  (HashMap<String,Object>)header.get("ResponseHeader");
	    			
	    			HashMap<String,Object> hostTxn =  (HashMap<String,Object>)resHeader.get("HostTransaction");
            		
            		String status  = (String)hostTxn.get("Status") == null ? "" : (String)hostTxn.get("Status");
            		
            		respMap.put("Status", status);
            		
	    			HashMap<String,Object> body =  (HashMap<String,Object>)fiXML.get("Body");
            		
            		HashMap<String,Object> executeFinacleRes =  (HashMap<String,Object>)body.get("executeFinacleScriptResponse");
            		
            		HashMap<String,Object> executeFinacleCustomData =  (HashMap<String,Object>)executeFinacleRes.get("executeFinacleScript_CustomData");
            		
            		String mobile  		= executeFinacleCustomData.get("Mobile") == null ? "" : (String)executeFinacleCustomData.get("Mobile");
            		String email 		= executeFinacleCustomData.get("Email") == null ? "" : (String)executeFinacleCustomData.get("Email");
            		String homePh 		= executeFinacleCustomData.get("HomePh") ==null ? "" : (String)executeFinacleCustomData.get("HomePh");
            		String salutation 	= executeFinacleCustomData.get("Salutation") == null ? "" : (String)executeFinacleCustomData.get("Salutation");
            		String firstName 	= executeFinacleCustomData.get("FirstName") == null ? "" : (String)executeFinacleCustomData.get("FirstName");
            		String lastName 	= executeFinacleCustomData.get("LastName") == null ? "" : (String)executeFinacleCustomData.get("LastName");
            		String citizenship  = executeFinacleCustomData.get("Citizenship") == null ? "" : (String)executeFinacleCustomData.get("Citizenship");
            		String address1 	= executeFinacleCustomData.get("address1") == null ? "" : (String)executeFinacleCustomData.get("address1");
            		String address2 	= executeFinacleCustomData.get("address2") == null ? "" : (String)executeFinacleCustomData.get("address2");
            		String city 		= executeFinacleCustomData.get("city") == null ? "" : (String)executeFinacleCustomData.get("city");
            		String state 		= executeFinacleCustomData.get("state") == null ? "" : (String)executeFinacleCustomData.get("state");
            		String cntry		= executeFinacleCustomData.get("cntry") == null ? "" : (String)executeFinacleCustomData.get("cntry");
            		String pin 			= executeFinacleCustomData.get("pin") == null ? "" : (String)executeFinacleCustomData.get("pin");
            		String commaddress1 = executeFinacleCustomData.get("commaddress1") == null ? "" : (String)executeFinacleCustomData.get("commaddress1");
            		String commaddress2 = executeFinacleCustomData.get("commaddress2") == null ? "" : (String)executeFinacleCustomData.get("commaddress2");
            		String commcity 	= executeFinacleCustomData.get("commcity") == null ? "" : (String)executeFinacleCustomData.get("commcity");
            		String commstate 	= executeFinacleCustomData.get("commstate") == null ? "" : (String)executeFinacleCustomData.get("commstate");
            		String commcntry 	= executeFinacleCustomData.get("commcntry") == null ? "" : (String)executeFinacleCustomData.get("commcntry");
            		String commpin 		= executeFinacleCustomData.get("commpin") == null ? "" : (String)executeFinacleCustomData.get("commpin");
            		String dob 			= executeFinacleCustomData.get("DOB") == null ? "" : (String)executeFinacleCustomData.get("DOB");
            		String placeOfBirth = executeFinacleCustomData.get("PlaceOfBirth") == null ? "" : (String)executeFinacleCustomData.get("PlaceOfBirth");
            		String gender 		= executeFinacleCustomData.get("Gender") == null ? "" : (String)executeFinacleCustomData.get("Gender");
            		String motherMaidenName	= executeFinacleCustomData.get("MotherMaidenName") == null ? "" : (String)executeFinacleCustomData.get("MotherMaidenName");
            		String custRating 		= executeFinacleCustomData.get("CustRating") == null ? "" : (String)executeFinacleCustomData.get("CustRating");
            		String custRateDate 	= executeFinacleCustomData.get("CustRateDate") == null ? "" : (String)executeFinacleCustomData.get("CustRateDate");
            		String SIN_NO 			= executeFinacleCustomData.get("SIN_NO") == null ? "" : (String)executeFinacleCustomData.get("SIN_NO");
            		String incomeNature 	= executeFinacleCustomData.get("IncomeNature") == null ? "" : (String)executeFinacleCustomData.get("IncomeNature");
            		String cityDesc 		= executeFinacleCustomData.get("cityDesc") == null ? "" : (String)executeFinacleCustomData.get("cityDesc");
            		String title 			= executeFinacleCustomData.get("ProfessionOrTitle") == null ? "" : (String)executeFinacleCustomData.get("ProfessionOrTitle");
            		String empdesig 		= executeFinacleCustomData.get("EmpDesig") == null ? "" : (String)executeFinacleCustomData.get("EmpDesig");
            		String PEP_HIO 			= executeFinacleCustomData.get("PEP_HIO") == null ? "" : (String)executeFinacleCustomData.get("PEP_HIO");
            		String natureOfProf 		= executeFinacleCustomData.get("NatureOfProf") == null ? "" : (String)executeFinacleCustomData.get("NatureOfProf");
            		String countryOfBirthDesc 	= executeFinacleCustomData.get("CountryOfBirthDesc") == null ? "" : (String)executeFinacleCustomData.get("CountryOfBirthDesc");
            		String countryOfBirth 	= executeFinacleCustomData.get("CountryOfBirth") == null ? "" : (String)executeFinacleCustomData.get("CountryOfBirth");
            		String primbusfunc 	= executeFinacleCustomData.get("primbusfunc") == null ? "" : (String)executeFinacleCustomData.get("primbusfunc");
            		String commcityDesc 	= executeFinacleCustomData.get("commcityDesc") == null ? "" : (String)executeFinacleCustomData.get("commcityDesc");
            		String industry 	= executeFinacleCustomData.get("industry") == null ? "" : (String)executeFinacleCustomData.get("industry");
            		String compname 	= executeFinacleCustomData.get("compname") == null ? "" : (String)executeFinacleCustomData.get("compname");
            		
            		//HashMap<String,Object> primaryIDData =  (HashMap<String,Object>)executeFinacleCustomData.get("PrimaryID");
            		//HashMap<String,Object> secondaryIDDData =  (HashMap<String,Object>)executeFinacleCustomData.get("SecondaryID");
            		//HashMap<String,Object> passportData =  (HashMap<String,Object>)executeFinacleCustomData.get("Passport");	
            		
        			String  passDocCode = "", passRefNum = "", passIssDate = "", passExpDate = "", passIssCntry = "", passDocType = "",
        					priDocCode	 = "", priRefNum = "", priIssDate = "", priExpDate = "", priIssCntry = "", priDocType = "",
        				    secDocCode	 = "", secRefNum = "", secIssDate = "",secExpDate = "", secIssCntry = "", secDocType = "";
            		
        			Object objPri = executeFinacleCustomData.get("PrimaryID");
            		Object objSec = executeFinacleCustomData.get("SecondaryID");
            		Object objPass = executeFinacleCustomData.get("Passport");
            		
            		RGUtil rgUtil = new RGUtil();
            		
            		if(null != objPri && objPri instanceof HashMap)
                	{
            			HashMap<String,Object> primaryIDData =  (HashMap<String,Object>)executeFinacleCustomData.get("PrimaryID");

                		if(null != primaryIDData && primaryIDData.size() > 0 )
            			{
                			 priDocCode 	= primaryIDData.get("DocCode") == null ? "" : (String)primaryIDData.get("DocCode");
                			 priRefNum 		= primaryIDData.get("RefNum") == null ? "" : (String)primaryIDData.get("RefNum");
                			 priIssDate 	= primaryIDData.get("IssDate") == null ? "" : (String)primaryIDData.get("IssDate");
                			 priExpDate 	= primaryIDData.get("ExpDate") == null ? "" : (String)primaryIDData.get("ExpDate");
                			 priIssCntry 	= primaryIDData.get("IssCntry") == null ? "" : (String)primaryIDData.get("IssCntry");
                			 priDocType 	= primaryIDData.get("DocType") == null ? "" : (String)primaryIDData.get("DocType");
            			}
                		
                		respMap.put("priDocCode", priDocCode);	
                		respMap.put("priRefNum", priRefNum);	
                		respMap.put("priIssDate", priIssDate);	
                		respMap.put("priExpDate", priExpDate);	
                		respMap.put("priIssCntry", priIssCntry);	
                		respMap.put("priDocType", priDocType);
                	}
                	else if(null != objPri && objPri instanceof ArrayList)
                	{
                		ArrayList primaryIDData =null;
                		String maxPriExpDate ="";
                		try
                		{
                			 primaryIDData =  (ArrayList) executeFinacleCustomData.get("PrimaryID");
                		
                			for (int i = 0; i < primaryIDData.size(); i++) 
                			{
                				HashMap<String,Object> a = (HashMap<String,Object>)primaryIDData.get(i);
                				
                    			if(null != a && a.size() > 0 )
                    			{
                    				 priDocCode 	= a.get("DocCode") == null ? "" : (String)a.get("DocCode");
    	                   			 priRefNum 		= a.get("RefNum")  == null ? "" : (String)a.get("RefNum");
    	                   			 priIssDate 	= a.get("IssDate") == null ? "" : (String)a.get("IssDate");
    	                   			 priExpDate 	= a.get("ExpDate") == null ? "" : (String)a.get("ExpDate");
    	                   			 priIssCntry 	= a.get("IssCntry")== null ? "" : (String)a.get("IssCntry");
    	                   			 priDocType 	= a.get("DocType") == null ? "" : (String)a.get("DocType");
                    			}
                    			
                    			HashMap<String,Object> finalRes = new HashMap<String,Object>();
                    			
                    			finalRes.put("priDocCode_"+i,priDocCode);
                    			finalRes.put("priRefNum_"+i,priRefNum);
                    			finalRes.put("priIssDate_"+i,priIssDate);
                    			finalRes.put("priExpDate_"+i,priExpDate);
                    			finalRes.put("priIssCntry_"+i,priIssCntry);
                    			finalRes.put("priDocType_"+i,priDocType);
                    			
                    			if(i == 0)
                    			{
                    				maxPriExpDate = (String)finalRes.get("priExpDate_"+i);
                    			}
                    			
                    			int day =  rgUtil.calculateDaysDifference(maxPriExpDate, priExpDate, "dd-MM-yyyy",groupId);
                    			
                    			if(day > 0)
                    			{
                    				maxPriExpDate = (String)finalRes.get("priExpDate_"+i);
                    			}
                    			
                    			if(maxPriExpDate.equals((String)finalRes.get("priExpDate_"+i)))
                    			{
                    				respMap.put("priDocCode", priDocCode);	
                            		respMap.put("priRefNum", priRefNum);	
                            		respMap.put("priIssDate", priIssDate);	
                            		respMap.put("priExpDate", priExpDate);	
                            		respMap.put("priIssCntry", priIssCntry);	
                            		respMap.put("priDocType", priDocType);	
                    			}	
							}
                		}
                		catch (Exception e) {
                			e.printStackTrace();
                			//System.out.println(" Error while parsing primary id dtls  : " , "API_Integrations.java", "iCore_Profile_Inquiry", e, Logger.CRITICAL, groupId);
						}
                	}
            		
            		if(null != objSec && objSec instanceof HashMap)
                	{
            			HashMap<String,Object> secondaryIDDData =  (HashMap<String,Object>)executeFinacleCustomData.get("SecondaryID");
            			
            			if(null != secondaryIDDData && secondaryIDDData.size() > 0 )
            			{
            				 secDocCode 	= secondaryIDDData.get("DocCode") == null ? "" : (String)secondaryIDDData.get("DocCode");
                			 secRefNum 		= secondaryIDDData.get("RefNum") == null ? "" : (String)secondaryIDDData.get("RefNum");
                			 secIssDate 	= secondaryIDDData.get("IssDate") == null ? "" : (String)secondaryIDDData.get("IssDate");
                			 secExpDate 	= secondaryIDDData.get("ExpDate") == null ? "" : (String)secondaryIDDData.get("ExpDate");
                			 secIssCntry 	= secondaryIDDData.get("IssCntry") == null ? "" : (String)secondaryIDDData.get("IssCntry");
                			 secDocType 	= secondaryIDDData.get("DocType") == null ? "" : (String)secondaryIDDData.get("DocType");
            			}
            			
            			respMap.put("secDocCode", secDocCode);	
                		respMap.put("secRefNum", secRefNum);	
                		respMap.put("secIssDate", secIssDate);	
                		respMap.put("secExpDate", secExpDate);	
                		respMap.put("secIssCntry", secIssCntry);	
                		respMap.put("secDocType", secDocType);
                	}
            		else if(null != objSec && objSec instanceof ArrayList)
                	{
                		ArrayList secondaryIDDData =null;
                		String maxSecExpDate ="";
                		try
                		{
                			secondaryIDDData =  (ArrayList) executeFinacleCustomData.get("SecondaryID");
                		
                			for (int i = 0; i < secondaryIDDData.size(); i++) 
                			{
                				HashMap<String,Object> arr = (HashMap<String,Object>)secondaryIDDData.get(i);
                				
                    			if(null != arr && arr.size() > 0 )
                    			{
                    				secDocCode 	= arr.get("DocCode") == null ? "" : (String)arr.get("DocCode");
                    				secRefNum 	= arr.get("RefNum")  == null ? "" : (String)arr.get("RefNum");
                    				secIssDate 	= arr.get("IssDate") == null ? "" : (String)arr.get("IssDate");
                    				secExpDate 	= arr.get("ExpDate") == null ? "" : (String)arr.get("ExpDate");
                    				secIssCntry = arr.get("IssCntry")== null ? "" : (String)arr.get("IssCntry");
                    				secDocType 	= arr.get("DocType") == null ? "" : (String)arr.get("DocType");
                    			}
                    			
                    			HashMap<String,Object> finalRes = new HashMap<String,Object>();
                    			
                    			finalRes.put("secDocCode_"+i,secDocCode);
                    			finalRes.put("secRefNum_"+i,secRefNum);
                    			finalRes.put("secIssDate_"+i,secIssDate);
                    			finalRes.put("secExpDate_"+i,secExpDate);
                    			finalRes.put("secIssCntry_"+i,secIssCntry);
                    			finalRes.put("secDocType_"+i,secDocType);
                    			
                    			if(i == 0)
                    			{
                    				maxSecExpDate = (String)finalRes.get("secExpDate_"+i);
                    			}
                    			
                    			int day =  rgUtil.calculateDaysDifference(maxSecExpDate, secExpDate, "dd-MM-yyyy","IUK");
                    			
                    			if(day > 0)
                    			{
                    				maxSecExpDate = (String)finalRes.get("secExpDate_"+i);
                    			}
                    			
                    			if(maxSecExpDate.equals((String)finalRes.get("secExpDate_"+i)))
                    			{
                    				respMap.put("secDocCode", secDocCode);	
                            		respMap.put("secRefNum", secRefNum);	
                            		respMap.put("secIssDate", secIssDate);	
                            		respMap.put("secExpDate", secExpDate);	
                            		respMap.put("secIssCntry", secIssCntry);	
                            		respMap.put("secDocType", secDocType);
                    			}	
							}
                		}
                		catch (Exception e) {
                			e.printStackTrace();
                			//System.out.println(" Error while parsing secondary id dtls  : " , "API_Integrations.java", "iCore_Profile_Inquiry", e, Logger.CRITICAL, groupId);
    					}
                	}
        			
            		if(null != objPass && objPass instanceof HashMap)
                	{
            			HashMap<String,Object> passportData =  (HashMap<String,Object>)executeFinacleCustomData.get("Passport");
            			
            			if(null != passportData && passportData.size() > 0 )
            			{
    	        			 passDocCode	= passportData.get("DocCode") == null ? "" : (String)passportData.get("DocCode");
    	        			 passRefNum 	= passportData.get("RefNum") == null ? "" : (String)passportData.get("RefNum");
    	        			 passIssDate 	= passportData.get("IssDate") == null ? "" : (String)passportData.get("IssDate");
    	        			 passExpDate 	= passportData.get("ExpDate") == null ? "" : (String)passportData.get("ExpDate");
    	        			 passIssCntry 	= passportData.get("IssCntry") == null ? "" : (String)passportData.get("IssCntry");
    	        			 passDocType 	= passportData.get("DocType") == null ? "" : (String)passportData.get("DocType");
    	        			 
    	        			 respMap.put("passDocCode", passDocCode);	
    	             		 respMap.put("passRefNum", passRefNum);	
    	             		 respMap.put("passIssDate", passIssDate);	
    	             		 respMap.put("passExpDate", passExpDate);	
    	             		 respMap.put("passIssCntry", passIssCntry);	
    	             		 respMap.put("passDocType", passDocType);
            			}
                	}
            		else if(null != objPass && objPass instanceof ArrayList)
                	{
                		ArrayList passportData =null;
                		String maxpassExpDate ="";
                		try
                		{
                			passportData =  (ArrayList) executeFinacleCustomData.get("Passport");
                		
                			for (int i = 0; i < passportData.size(); i++) 
                			{
                				HashMap<String,Object> arr = (HashMap<String,Object>)passportData.get(i);
                				
                    			if(null != arr && arr.size() > 0 )
                    			{
                    				passDocCode 	= arr.get("DocCode") == null ? "" : (String)arr.get("DocCode");
                    				passRefNum 		= arr.get("RefNum")  == null ? "" : (String)arr.get("RefNum");
                    				passIssDate 	= arr.get("IssDate") == null ? "" : (String)arr.get("IssDate");
                    				passExpDate 	= arr.get("ExpDate") == null ? "" : (String)arr.get("ExpDate");
                    				passIssCntry 	= arr.get("IssCntry")== null ? "" : (String)arr.get("IssCntry");
                    				passDocType 	= arr.get("DocType") == null ? "" : (String)arr.get("DocType");
                    			}
                    			
                    			HashMap<String,Object> finalRes = new HashMap<String,Object>();
                    			
                    			finalRes.put("passDocCode_"+i,passDocCode);
                    			finalRes.put("passRefNum_"+i,passRefNum);
                    			finalRes.put("passIssDate_"+i,passIssDate);
                    			finalRes.put("passExpDate_"+i,passExpDate);
                    			finalRes.put("passIssCntry_"+i,passIssCntry);
                    			finalRes.put("passDocType_"+i,passDocType);
                    			
                    			if(i == 0)
                    			{
                    				maxpassExpDate = (String)finalRes.get("passExpDate_"+i);
                    			}
                    			
                    			int day =  rgUtil.calculateDaysDifference(maxpassExpDate, passExpDate, "dd-MM-yyyy",groupId);
                    			
                    			if(day > 0)
                    			{
                    				maxpassExpDate = (String)finalRes.get("passExpDate_"+i);
                    			}
                    			
                    			if(maxpassExpDate.equals((String)finalRes.get("passExpDate_"+i)))
                    			{
                    				respMap.put("passDocCode", passDocCode);	
                            		respMap.put("passRefNum", passRefNum);	
                            		respMap.put("passIssDate", passIssDate);	
                            		respMap.put("passExpDate", passExpDate);	
                            		respMap.put("passIssCntry", passIssCntry);	
                            		respMap.put("passDocType", passDocType);
                    			}	
							}
                		}
                		catch (Exception e) {
                			e.printStackTrace();
                			//System.out.println(" Error while parsing passpory id dtls  : " , "API_Integrations.java", "iCore_Profile_Inquiry", e, Logger.CRITICAL, groupId);
    					}
                	}
        			
            		respMap.put("Mobile", mobile);	
            		respMap.put("Email", email);	
            		respMap.put("HomePh", homePh);	
            		respMap.put("Salutation", salutation);	
            		respMap.put("FirstName", firstName);	
            		respMap.put("LastName", lastName);	
            		respMap.put("Citizenship", citizenship);	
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
            		respMap.put("DOB", dob);	
            		respMap.put("PlaceOfBirth", placeOfBirth);	
            		respMap.put("Gender", gender);	
            		respMap.put("MotherMaidenName", motherMaidenName);	
            		respMap.put("CustRating", custRating);	
            		respMap.put("CustRateDate", custRateDate);	
            		respMap.put("SIN_NO", SIN_NO);	
            		respMap.put("IncomeNature", incomeNature);
            		respMap.put("cityDesc", cityDesc);            		
            		respMap.put("title", title);
            		respMap.put("empdesig", empdesig);
            		respMap.put("PEP_HIO", PEP_HIO);
            		respMap.put("NatureOfProf", natureOfProf);
            		respMap.put("CountryOfBirthDesc", countryOfBirthDesc);
            		respMap.put("CountryOfBirth", countryOfBirth);
            		respMap.put("primbusfunc", primbusfunc);
            		respMap.put("commcityDesc", commcityDesc);
            		respMap.put("compname", compname);	
            		respMap.put("industry", industry);
				}
        		else if("iCore_Customer_Account_Inquiry".equals(tagName))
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
        	}
        }
        catch (Exception e) {
			// TODO: handle exception
		}
        
        return respMap;
	}
	
	public static int calculateDaysDifference(String startDate, String endDate, String format,String groupId)
	{
		int result = -1;
		
		if(!"".equals(startDate) && !"".equals(endDate))
		{
	    	try
	    	{
	    		SimpleDateFormat sdf = new SimpleDateFormat( format);
	        	Date date1 = sdf.parse(startDate);
	        	Date date2 = sdf.parse(endDate);
				
				String diff =""+((date2.getTime() - date1.getTime())/(1000*60*60*24));
				result = Integer.parseInt(diff);
	
	    	}
	    	catch(Exception ex)
	    	{
	    		///System.out.println("Error in calculateDaysDifference1  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
	    	}
		}
		else
		{
		}
		
		return result;
	}
	
	public static String getAccountNumberDetails(String modifyPvtDataField125,String schemeCodes)
	{
		String accountNumbers = "";
	  	ArrayList<String> lstData = new ArrayList<String>();
        try
        {
            String [] array = modifyPvtDataField125.split("(?<=\\G.{139})") ;
       
            //System.out.println(java.util.Arrays.toString(array));
            for(int i=0; i < array.length ; i++)
            {
                String strData = array[i];
                if(strData.length() > 15)
                {	
	                String accountNumber = strData.substring(0,16);
	                String strAccountType = strData.substring(16, 19);
	                String accBalance = strData.substring(20, 36);
	                String accBalanceCurrency = strData.substring(19, strData.length());
	                String accStatus = strData.substring(39, 40);
	                String accSchemeCode = strData.substring(49, 54);
               
	                if(accBalanceCurrency.indexOf("CAD") > -1)
	                {
		                lstData.add(accountNumber+"~"+strAccountType);   
		                
		                if("CAA".equalsIgnoreCase(strAccountType) || "SBA".equalsIgnoreCase(strAccountType))
		                {
	                		if(schemeCodes.indexOf(accSchemeCode) > -1 )
	                		{
	                			accountNumbers = accountNumbers + accountNumber+"~"+strAccountType+"~"+accStatus+"~"+accBalance+":";
	                		}
		                }
	                }
            	}
            }
        }
        catch(Exception ex)
        {
			System.out.println("Error in getPropertyValue() : modifyPvtDataField125 : " + modifyPvtDataField125);
        }
        return accountNumbers;
	}
}
