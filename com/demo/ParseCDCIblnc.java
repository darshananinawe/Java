package com.demo;

import java.util.HashMap;

import com.api.remitGuru.component.util.XmlParser;

public class ParseCDCIblnc {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		String  apiResp = "<XML>\r\n" + 
				"<MessageType DEFAULT=\"1210\" DT=\"numeric\" LSP=\"0\" MNL=\"4\" MXL=\"4\" PL=\"4\" PRE=\"mandatory\">1210</MessageType>\r\n" + 
				"<CustID DT=\"numeric\" IND=\"2\" LSP=\"2\" MNL=\"1\" MXL=\"19\" PL=\"12\" PRE=\"mandatory\">039301003506</CustID>\r\n" + 
				"<ProcCode DEFAULT=\"820000\" DT=\"numeric\" IND=\"3\" LSP=\"0\" MNL=\"6\" MXL=\"6\" PL=\"6\" PRE=\"mandatory\">820000</ProcCode>\r\n" + 
				"<TxnAmt DT=\"numeric\" IND=\"4\" LSP=\"0\" MNL=\"16\" MXL=\"16\" PL=\"16\" PRE=\"mandatory\">0000000000000000</TxnAmt>\r\n" + 
				"<STAN DT=\"alphabetnumericspaces\" IND=\"11\" LSP=\"0\" MNL=\"12\" MXL=\"12\" PL=\"12\" PRE=\"mandatory\">94964       </STAN>\r\n" + 
				"<LocalTxnDtTime DT=\"numeric\" IND=\"12\" LSP=\"0\" MNL=\"14\" MXL=\"14\" PL=\"14\" PRE=\"mandatory\">20230719111236</LocalTxnDtTime>\r\n" + 
				"<CaptureDt DT=\"numeric\" IND=\"17\" LSP=\"0\" MNL=\"8\" MXL=\"8\" PL=\"8\" PRE=\"mandatory\">20230719</CaptureDt>\r\n" + 
				"<AcqInstIdenCode DT=\"numeric\" IND=\"32\" LSP=\"2\" MNL=\"1\" MXL=\"11\" PL=\"3\" PRE=\"mandatory\">504642</AcqInstIdenCode>\r\n" + 
				"<ApprovalCode DT=\"numeric\" IND=\"38\" LSP=\"0\" MNL=\"6\" MXL=\"6\" PL=\"\" PRE=\"optional\"/>\r\n" + 
				"<ActCode DT=\"numeric\" IND=\"39\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">000</ActCode>\r\n" + 
				"<AddnDataPvt48 DT=\"alphabetnumericspecialspaces\" IND=\"48\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"102\" PRE=\"optional\">\r\n" + 
				"<ActBalance>\r\n" + 
				"<LedgerBalance DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000001302821117</LedgerBalance>\r\n" + 
				"<AvailableBalance DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000001302821117</AvailableBalance>\r\n" + 
				"<FundsInClearing DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000000000000</FundsInClearing>\r\n" + 
				"<FFDBalance DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000000000000</FFDBalance>\r\n" + 
				"<UserDefinedBalance DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000001302821117</UserDefinedBalance>\r\n" + 
				"<Currency DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"optional\">INR</Currency>\r\n" + 
				"<FallBackTime DT=\"numericspecial\" IND=\"48\" LSP=\"0\" MNL=\"14\" MXL=\"14\" PL=\"14\" PRE=\"optional\">              </FallBackTime>\r\n" + 
				"</ActBalance>\r\n" + 
				"</AddnDataPvt48>\r\n" + 
				"<CurDef DT=\"alphabet\" IND=\"49\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">INR</CurDef>\r\n" + 
				"<DeliveryChannelCtrlID DT=\"alphabetnumericspaces\" IND=\"123\" LSP=\"3\" MNL=\"1\" MXL=\"3\" PL=\"3\" PRE=\"mandatory\">ORP</DeliveryChannelCtrlID>\r\n" + 
				"<PvtDataField125 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"478\" PRE=\"optional\">\r\n" + 
				"<AcctDetails>\r\n" + 
				"<CustId DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"9\" MXL=\"9\" PL=\"9\" PRE=\"optional\">540143392</CustId>\r\n" + 
				"<CustomerName DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">RUPA SHAH                                                                       </CustomerName>\r\n" + 
				"<AccountName DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">Vira                                                                            </AccountName>\r\n" + 
				"<AccountOpenDate DT=\"numeric\" IND=\"125\" LSP=\"0\" MNL=\"8\" MXL=\"8\" PL=\"8\" PRE=\"optional\">20150114</AccountOpenDate>\r\n" + 
				"<AccountProduct DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"5\" MXL=\"5\" PL=\"5\" PRE=\"optional\">SBGEN</AccountProduct>\r\n" + 
				"<AccountType DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"3\" MXL=\"3\" PL=\"3\" PRE=\"optional\">SBA</AccountType>\r\n" + 
				"<AccountStatus DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"1\" MXL=\"1\" PL=\"1\" PRE=\"optional\">M</AccountStatus>\r\n" + 
				"<ModeOfOperation DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"5\" MXL=\"5\" PL=\"5\" PRE=\"optional\">SING </ModeOfOperation>\r\n" + 
				"<JointHolderName1 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">                                                                                </JointHolderName1>\r\n" + 
				"<JointHolderName2 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">                                                                                </JointHolderName2>\r\n" + 
				"<JointHolderName3 DT=\"alphabetnumericspaces\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">                                                                                </JointHolderName3>\r\n" + 
				"<GLSubheadCode DT=\"alphabetnumeric\" IND=\"125\" LSP=\"0\" MNL=\"5\" MXL=\"5\" PL=\"5\" PRE=\"optional\">08050</GLSubheadCode>\r\n" + 
				"<AccountSolId DT=\"alphabetnumeric\" IND=\"125\" LSP=\"0\" MNL=\"8\" MXL=\"8\" PL=\"8\" PRE=\"optional\">0393    </AccountSolId>\r\n" + 
				"<DrawingPower DT=\"numericspecial\" IND=\"125\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000000000000</DrawingPower>\r\n" + 
				"<LienAmount DT=\"numericspecial\" IND=\"125\" LSP=\"0\" MNL=\"17\" MXL=\"17\" PL=\"17\" PRE=\"optional\">+0000000000000000</LienAmount>\r\n" + 
				"</AcctDetails>\r\n" + 
				"</PvtDataField125>\r\n" + 
				"<PvtDataField126 DT=\"alphabetnumericspaces\" IND=\"126\" LSP=\"3\" MNL=\"1\" MXL=\"999\" PL=\"478\" PRE=\"optional\"/>\r\n" + 
				"<ActDescription DT=\"alphabet\" IND=\"127\" LSP=\"3\" MNL=\"01\" MXL=\"50\" PL=\"\" PRE=\"optional\">FOMAN|R1|NA|</ActDescription>\r\n" + 
				"</XML>",groupId = "ICA";
		
		if(null != apiResp && !"".equals(apiResp))
		{
			try 
			{
				parsedResponse = convertXMLToHashMap(apiResp, groupId,"CDCI_BAL_INQ");
			} 
			catch (Throwable t) 
			{
				t.printStackTrace();
				//Logger.log("Error while parsing CDCI_BALINQ_Integration response", "API_Integrations.java", "CDCI_BALINQ_Integration", t, Logger.CRITICAL, groupId);
			}
		}
		
		System.out.println("CDCI_BALINQ_Integration parsedResponse :"+parsedResponse);
		
		String ledgerBal = "", availBal = "", fundsClr = "", ffdBal = "", usrDefBal = "", currency = "",actCode = "",accountType = "",accountStatus = "",accountProduct = "";
		
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			actCode = parsedResponse.get("ActCode") == null ? ""  : parsedResponse.get("ActCode").trim();
			ledgerBal = parsedResponse.get("LedgerBalance") == null ? ""  : parsedResponse.get("LedgerBalance").trim();
			availBal = parsedResponse.get("AvailableBalance")== null ? ""  : parsedResponse.get("AvailableBalance").trim();
			fundsClr = parsedResponse.get("FundsInClearing") == null ? ""  : parsedResponse.get("FundsInClearing").trim();
			ffdBal = parsedResponse.get("FFDBalance") == null ? ""  : parsedResponse.get("FFDBalance").trim();
			usrDefBal =  parsedResponse.get("UserDefinedBalance") == null ? ""  : parsedResponse.get("UserDefinedBalance").trim();
			currency =  parsedResponse.get("Currency") == null ? ""  : parsedResponse.get("Currency").trim();
			accountType =  parsedResponse.get("AccountType") == null ? ""  : parsedResponse.get("AccountType").trim();
			accountStatus =  parsedResponse.get("AccountStatus") == null ? ""  : parsedResponse.get("AccountStatus").trim();
			accountProduct =  parsedResponse.get("AccountProduct") == null ? ""  : parsedResponse.get("AccountProduct").trim();
		}

		System.out.println("actCode :" + actCode + " ledgerBal :"+ledgerBal  + " accountType :"+accountType + " accountStatus :"+accountStatus + " accountProduct :"+ accountProduct);
		
	}
	
	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	
        	//System.out.println("tagName : " + tagName +  " actual Response  : " + xmlString);

        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	//System.out.println("xmlMap : " + xmlMap);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        	

	 if("CDCI_BAL_INQ".equals(tagName))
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
 		
	 		HashMap<String,Object> addnDataPvt125 =  (HashMap<String,Object>)xml.get("PvtDataField125");
	 		
	 		HashMap<String,Object> AcctDetails =  (HashMap<String,Object>)addnDataPvt125.get("AcctDetails");
	 		
	 		HashMap<String,Object> AccountType =  (HashMap<String,Object>)AcctDetails.get("AccountType");
	 		
	 		String saccType = (String)AccountType.get("<<value>>");
	 		
	 		respMap.put("AccountType", saccType);
	 		
	 		HashMap<String,Object> AccountStatus =  (HashMap<String,Object>)AcctDetails.get("AccountStatus");
	 		
	 		String saccStatus = (String)AccountStatus.get("<<value>>");
	 		
	 		respMap.put("AccountStatus", saccStatus);
	 		
	 		HashMap<String,Object> AccountProduct =  (HashMap<String,Object>)AcctDetails.get("AccountProduct");
	 		
	 		String saccProduct = (String)AccountProduct.get("<<value>>");
	 		
	 		respMap.put("AccountProduct", saccProduct);
 		
 		}
 		
 		if(xml.containsKey("AddnDataPvt48"))
 		{
     		HashMap<String,Object> addnDataPvt48 =  (HashMap<String,Object>)xml.get("AddnDataPvt48");
     		
     		HashMap<String,Object> actBalance =  (HashMap<String,Object>)addnDataPvt48.get("ActBalance");
     		
     		HashMap<String,Object> ledgerBal =  (HashMap<String,Object>)actBalance.get("LedgerBalance");
     		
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
