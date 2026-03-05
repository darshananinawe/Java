package com.demo;

import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.XmlParser;

public class Cdcibenetest {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String actCode = "",balances = "",reservedPvtUse = "",customerId = "",customerName = "",accountName = "",schemeCode = "",accType = "",accStatus = "",
				jHName1 = "", jHName2 = "", jHName3 = "", jHName4 = "";
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		String groupId= "IUK", 
			   res = "<XML>\r\n" + 
			   		"	<MessageType DEFAULT=\"1210\" DT=\"numeric\" LSP=\"0\" MNL=\"4\" MXL=\"4\" PL=\"4\" PRE=\"mandatory\">1210</MessageType>\r\n" + 
			   		"	<CustID DT=\"numeric\" IND=\"2\" LSP=\"2\" MNL=\"1\" MXL=\"19\" PL=\"12\" PRE=\"mandatory\">000401000023</CustID>\r\n" + 
			   		"	<ProcCode DEFAULT=\"820000\" DT=\"numeric\" IND=\"3\" LSP=\"0\" MNL=\"6\" MXL=\"6\" PL=\"6\" PRE=\"mandatory\">820000</ProcCode>\r\n" + 
			   		"	<TxnAmt DT=\"numeric\" IND=\"4\" LSP=\"0\" MNL=\"16\" MXL=\"16\" PL=\"16\" PRE=\"mandatory\">0000000000000000</TxnAmt>\r\n" + 
			   		"	<STAN DT=\"alphabetnumericspaces\" IND=\"11\" LSP=\"0\" MNL=\"12\" MXL=\"12\" PL=\"12\" PRE=\"mandatory\">000000009472</STAN>\r\n" + 
			   		"	<LocalTxnDtTime DT=\"numeric\" IND=\"12\" LSP=\"0\" MNL=\"14\" MXL=\"14\" PL=\"14\" PRE=\"mandatory\">20220621173618</LocalTxnDtTime>\r\n" + 
			   		"	<CaptureDt DT=\"numeric\" IND=\"17\" LSP=\"0\" MNL=\"8\" MXL=\"8\" PL=\"8\" PRE=\"mandatory\">20220621</CaptureDt>\r\n" + 
			   		"	<AcqInstIdenCode DT=\"numeric\" IND=\"32\" LSP=\"2\" MNL=\"1\" MXL=\"11\" PL=\"3\" PRE=\"mandatory\">010</AcqInstIdenCode>\r\n" + 
			   		"	<ApprovalCode DT=\"numeric\" IND=\"38\" LSP=\"0\" MNL=\"6\" MXL=\"6\" PL=\"\" PRE=\"optional\"/>\r\n" + 
			   		"	<ActCode DT=\"numeric\" IND=\"39\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">000</ActCode>\r\n" + 
			   		"	<AddnDataPvt48 DT=\"alphabetnumericspecialspaces\" IND=\"48\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"102\" PRE=\"optional\">\r\n" + 
			   		"		<ActBalance>\r\n" + 
			   		"			<LedgerBalance DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000002335784</LedgerBalance>\r\n" + 
			   		"			<AvailableBalance DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000002335784</AvailableBalance>\r\n" + 
			   		"			<FundsInClearing DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000000000000</FundsInClearing>\r\n" + 
			   		"			<FFDBalance DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000000000000</FFDBalance>\r\n" + 
			   		"			<UserDefinedBalance DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000002335784</UserDefinedBalance>\r\n" + 
			   		"			<Currency DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"optional\">INR</Currency>\r\n" + 
			   		"			<FallBackTime DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"14\" MXL=\"14\" PL=\"14\" PRE=\"optional\"></FallBackTime>\r\n" + 
			   		"		</ActBalance>\r\n" + 
			   		"	</AddnDataPvt48>\r\n" + 
			   		"	<CurDef DT=\"alphabet\" IND=\"49\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">INR</CurDef>\r\n" + 
			   		"	<DeliveryChannelCtrlID DT=\"alphabetnumericspaces\" IND=\"123\" LSP=\"3\" MNL=\"1\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">ORP</DeliveryChannelCtrlID>\r\n" + 
			   		"	<PvtDataField125 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"478\" PRE=\"optional\">\r\n" + 
			   		"		<AcctDetails>\r\n" + 
			   		"			<CustId DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"9\" MXL=\"9\" PL=\"9\" PRE=\"optional\">558269838</CustId>\r\n" + 
			   		"			<CustomerName DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">SAI KADAM   TRUPTI KADAM                                                        </CustomerName>\r\n" + 
			   		"			<AccountName DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">SAI KADAM   TRUPTI KADAM                                                        </AccountName>\r\n" + 
			   		"			<AccountOpenDate DT=\"numeric\" IND=\"125\" LSP=\"0\" MNL=\"8\" MXL=\"8\" PL=\"8\" PRE=\"optional\">20171205</AccountOpenDate>\r\n" + 
			   		"			<AccountProduct DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"5\" MXL=\"5\" PL=\"5\" PRE=\"optional\">SBGEN</AccountProduct>\r\n" + 
			   		"			<AccountType DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"optional\">SBA</AccountType>\r\n" + 
			   		"			<AccountStatus DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"1\" MXL=\"1\" PL=\"1\" PRE=\"optional\">D</AccountStatus>\r\n" + 
			   		"			<ModeOfOperation DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"5\" MXL=\"5\" PL=\"5\" PRE=\"optional\">ERS  </ModeOfOperation>\r\n" + 
			   		"			<JointHolderName1 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">TRUPTI KADAM                                                                    </JointHolderName1>\r\n" + 
			   		"			<JointHolderName2 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\"></JointHolderName2>\r\n" + 
			   		"			<JointHolderName3 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\"></JointHolderName3>\r\n" + 
			   		"			<GLSubheadCode DT=\"alphabetnumeric\" IND=\"125\" LSP=\"0\" MNL=\"5\" MXL=\"5\" PL=\"5\" PRE=\"optional\">08050</GLSubheadCode>\r\n" + 
			   		"			<AccountSolId DT=\"alphabetnumeric\" IND=\"125\" LSP=\"0\" MNL=\"8\" MXL=\"8\" PL=\"8\" PRE=\"optional\">0004    </AccountSolId>\r\n" + 
			   		"			<DrawingPower DT=\"numericspecial\" IND=\"125\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000000000000</DrawingPower>\r\n" + 
			   		"			<LienAmount DT=\"numericspecial\" IND=\"125\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000000000000</LienAmount>\r\n" + 
			   		"		</AcctDetails>\r\n" + 
			   		"	</PvtDataField125>\r\n" + 
			   		"	<PvtDataField126 DT=\"alphabetnumericspaces\" IND=\"126\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"478\" PRE=\"optional\"/>\r\n" + 
			   		"	<ActDescription DT=\"alphabet\" IND=\"127\" LSP=\"3\" MNL=\"01\" MXL=\"50\" PL=\"\" PRE=\"optional\"/>\r\n" + 
			   		"</XML>",res1 = "<XML>\r\n" + 
			   				"                <MessageType>1210</MessageType>\r\n" + 
			   				"                <ProcCode>820000</ProcCode>\r\n" + 
			   				"                <ActCode>950</ActCode>\r\n" + 
			   				"            </XML>";
		
		res = res.replaceAll("&", "");
		if(null != res1 && !"".equals(res1))
		{
			try 
			{
				parsedResponse = convertXMLToHashMap(res, groupId,"CDCI");
			} 
			catch (Throwable t) 
			{
				//Logger.log("Error while parsing cdci response", "API_Integrations.java", "CDCI_Integrations", t, Logger.CRITICAL, groupId);
			}
		}
		
		System.out.println("parsedResponse CDCI : " +parsedResponse  + " length :"+parsedResponse.size());

		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			actCode = parsedResponse.get("ActCode") == null ? ""  : parsedResponse.get("ActCode").trim();
			balances = parsedResponse.get("AvailableBalance") == null ? ""  : parsedResponse.get("AvailableBalance").trim();
			reservedPvtUse = parsedResponse.get("PvtDataField125")== null ? ""  : parsedResponse.get("PvtDataField125").trim();
			customerId = parsedResponse.get("CustId") == null ? ""  : parsedResponse.get("CustId").trim();
			customerName = parsedResponse.get("CustomerName") == null ? ""  : parsedResponse.get("CustomerName").trim();
			accountName =  parsedResponse.get("AccountName") == null ? ""  : parsedResponse.get("AccountName").trim();
			schemeCode =  parsedResponse.get("AccountProduct") == null ? ""  : parsedResponse.get("AccountProduct").trim();
			accType =  parsedResponse.get("AccountType") == null ? ""  : parsedResponse.get("AccountType").trim();
			accStatus =  parsedResponse.get("AccountStatus") == null ? ""  : parsedResponse.get("AccountStatus").trim();
			jHName1 =  parsedResponse.get("JointHolderName1") == null ? ""  : parsedResponse.get("JointHolderName1").trim();
			jHName2 =  parsedResponse.get("JointHolderName2") == null ? ""  : parsedResponse.get("JointHolderName2").trim();
			jHName3 =  parsedResponse.get("JointHolderName3") == null ? ""  : parsedResponse.get("JointHolderName3").trim();
			jHName4 =  parsedResponse.get("JointHolderName4") == null ? ""  : parsedResponse.get("JointHolderName4").trim();
		}
		
		System.out.println("actCode :" + actCode + "balances :"+balances  + "reservedPvtUse :"+reservedPvtUse + "customerId :"+customerId + "customerName :"+customerName + "accountName :"+accountName + "schemeCode :"+schemeCode + "accType :"+accType+ "accStatus :"+accStatus);

	}
	
	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	System.out.println(("xmlMap : " + xmlMap.toString()));
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		//need new method to add data in map as per below pattern(ContextData~EBVSIDResult) to get final result in single map
        		//HashMap<String,String> formulatedMap = new XmlParser().getFormulatedMap(xmlMap, groupId);
        		
        		//need to set all params from doc and set
        		//respMap.put("EBVSIDResult", formulatedMap.get("ContextData~EBVSIDResult"));
        		
        		//respMap.put("EBVSIDResult", "Pass");
        		
        		//respMap = xmlMap.get("ContextData");
        		
        		
        		if("CDCI".equals(tagName))
				{
        			
        			HashMap<String,Object> xml =  (HashMap<String,Object>)xmlMap.get("XML");
    		        
        			if(!xml.containsKey("AddnDataPvt48"))
            		{
            			respMap.put("ActCode", (String)xml.get("ActCode"));
            		}
            		else if(xml.containsKey("AddnDataPvt48"))
    		        {
	            		HashMap<String,Object> AddnDataPvt48 =  (HashMap<String,Object>)xml.get("AddnDataPvt48");
	            		
	            		HashMap<String,Object> ActBalance =  (HashMap<String,Object>)AddnDataPvt48.get("ActBalance");
	            		
	            		HashMap<String,Object> AvailableBalance =  (HashMap<String,Object>)ActBalance.get("AvailableBalance");
	            		
	            		String AvailableBalance1 = (String)AvailableBalance.get("<<value>>");
	            		
	            		respMap.put("AvailableBalance", AvailableBalance1);
	            		
	            		HashMap<String,Object> pvtDataField125 =  (HashMap<String,Object>)xml.get("PvtDataField125");
	                
	            		HashMap<String,Object> acctDetails =  (HashMap<String,Object>)pvtDataField125.get("AcctDetails");
	            		
	            		HashMap<String,Object> CustomerName =  (HashMap<String,Object>)acctDetails.get("CustomerName");
	            		
	            		String CustomerName1 = (String)CustomerName.get("<<value>>");
	            		
	            		respMap.put("CustomerName", CustomerName1);
	            		
	            		HashMap<String,Object> CustId =  (HashMap<String,Object>)acctDetails.get("CustId");            	
	            		
	            		String CustId1 = (String)CustId.get("<<value>>");
	            		
	            		respMap.put("CustId", CustId1);
	            		
	            		HashMap<String,Object> AccountName =  (HashMap<String,Object>)acctDetails.get("AccountName");
	            		
	            		String AccountName1 = (String)AccountName.get("<<value>>"); 
	            		
	            		respMap.put("AccountName", AccountName1);
	            		
	            		HashMap<String,Object> AccountType =  (HashMap<String,Object>)acctDetails.get("AccountType");
	            		
	            		String AccountType1 = (String)AccountType.get("<<value>>");
	            		
	            		respMap.put("AccountType", AccountType1);
	            		
	            		HashMap<String,Object> AccountStatus =  (HashMap<String,Object>)acctDetails.get("AccountStatus");
	            		
	            		String AccountStatus1 = (String)AccountStatus.get("<<value>>");
	            		
	            		respMap.put("AccountStatus", AccountStatus1);
						
	            		HashMap<String,Object> actCode =  (HashMap<String,Object>)xml.get("ActCode");
						
						String actCode1 = (String)actCode.get("<<value>>");
						
						respMap.put("ActCode", actCode1);
						
						HashMap<String,Object> accountProduct =  (HashMap<String,Object>)acctDetails.get("AccountProduct");
	            		
	            		String accountProductCode = (String)accountProduct.get("<<value>>");
	            		
	            		respMap.put("AccountProduct", accountProductCode);
	            		
	            		HashMap<String,Object> jointHolderName1 =  (HashMap<String,Object>)acctDetails.get("JointHolderName1");
	            		
	            		if(null != jointHolderName1)
	            		{
	            			String jointHolderName1Val = (String)jointHolderName1.get("<<value>>");
	                		
	                		respMap.put("JointHolderName1", jointHolderName1Val);
	            		}
	
	            		HashMap<String,Object> jointHolderName2 =  (HashMap<String,Object>)acctDetails.get("JointHolderName2");
	            		
	            		if(null != jointHolderName2)
	            		{
	            			String jointHolderName2Val = (String)jointHolderName2.get("<<value>>");
	                		
	                		respMap.put("JointHolderName2", jointHolderName2Val);
	            		}
	            		
	            		HashMap<String,Object> jointHolderName3 =  (HashMap<String,Object>)acctDetails.get("JointHolderName3");
	            		
	            		if(null != jointHolderName3)
	            		{
	            			String jointHolderName3Val = (String)jointHolderName3.get("<<value>>");
	                		
	                		respMap.put("JointHolderName3", jointHolderName3Val);
	            		}
	            		
	            		HashMap<String,Object> jointHolderName4 =  (HashMap<String,Object>)acctDetails.get("JointHolderName4");
	            		
	            		if(null != jointHolderName4)
	            		{
	            			String jointHolderName4Val = (String)jointHolderName4.get("<<value>>");
	                		
	                		respMap.put("JointHolderName4", jointHolderName4Val);
	            		}
    		        }
				}
        		else
        		{
	        		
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
			//Logger.log("Error in convertXMLToHashMap for queryString :"+xmlString+":", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
		}

        return respMap;
    }


}
