package com.demo;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.XmlParser;

public class CDCITest {

	public static void main(String[] args) {
		
		String res = "" , groupId ="IUK";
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
				"			<CustomerName DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">SAI KADAM & TRUPTI KADAM                                                        </CustomerName>\r\n" + 
				"			<AccountName DT=\"alphabet\" IND=\"125\" LSP=\"0\" MNL=\"80\" MXL=\"80\" PL=\"80\" PRE=\"optional\">SAI KADAM & TRUPTI KADAM                                                        </AccountName>\r\n" + 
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
				"	<ActDescription DT=\"alphabet\" IND=\"127\" LSP=\"3\" MNL=\"01\" MXL=\"50\" PL=\"\" PRE=\"optional\">HH3|R1|NA|</ActDescription>\r\n" + 
				"</XML>";
		//
		String actCode = "", ledgerBal = "", availBal = "", floatBal = "", usrDefBal = "", balCurrencyCode = "", rgtn = "", status = "F";
		// TODO Auto-generated method stub
		
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		if(null != res && !"".equals(res))
		{
			try 
			{
				parsedResponse = convertXMLToHashMap(res, groupId,"CDCI_STMNT_INQUIRY");
			} 
			catch (Throwable t) 
			{
				//Logger.log("Error while parsing CDCI_FUND_TRANSFER response", "API_Integrations.java", "CDCIFUND_Integration", t, Logger.CRITICAL, groupId);
			}
		}
		
		//System.out.println("parsedResponse : " +parsedResponse  + " length :"+parsedResponse.size() );
		
		String modifyPvtDataField125 = "100293683       SBA+0000000000000094CADA 8889    PS001ANIL KHANNA                                                                     ETHR 100400831       SBA+0000000000181785CADA 8889    PS001ANIL KHANNA                                                                     ONESG100400846       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 100408791       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 100438108       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 100646597       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 100873709       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 100913362       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 100945819       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 100945839       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 100975291       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 101166670       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 100695405       TDA+0000000000000000CADC 8889    RSPTDANIL  KHANNA                                                                    SING 101435029       TDA+0000000000000000CADC 8889    PT110ANIL  KHANNA                                                                    ETHR 101435028    ";
		String schemeCodes = ", CQ014, CQ015, CQ010, CQ011, PS001, PS002, SV020, SV021, CQ018, CQ019, CQ020, CQ021,";
		
		String accountNumbers = getAccountNumberDetails(modifyPvtDataField125,schemeCodes);
		
		System.out.println("accountNumbers :"+accountNumbers);
	}
	
	public static String getSubString(String dataStr, int sIndex, int eIndex,String groupId)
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
				//Logger.log("invalid Index : " + dataStr + " - " + sIndex + " - " + eIndex, "RGUtil.java", "RGUtil", null, Logger.CRITICAL,groupId);
				System.out.println("invalid Index : "+ " - " + sIndex + " - " + eIndex);
			}
		}
		catch(Throwable t)
		{
			//Logger.log("Error in getSubString", "RGUtil.java", "RGUtil", null, Logger.CRITICAL,groupId);
			System.out.println("Error in getSubString");
		}
			
		return res;
	}
	
	 
	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        try
        {
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);
        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		
        		//System.out.println("inside xmlmap not null : ");
        		
        		//need new method to add data in map as per below pattern(ContextData~EBVSIDResult) to get final result in single map
        		//HashMap<String,String> formulatedMap = new XmlParser().getFormulatedMap(xmlMap, groupId);
        		
        		//need to set all params from doc and set
        		//respMap.put("EBVSIDResult", formulatedMap.get("ContextData~EBVSIDResult"));
        		
        		//respMap.put("EBVSIDResult", "Pass");
        		
        		//respMap = xmlMap.get("ContextData");
        		
        			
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
        }
        catch(Throwable t)
		{
        	System.out.println("Error in convertXMLToHashMap for queryString :"+""+":");
		}

        return respMap;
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
                System.out.println("strData :"+strData.length());
                
                if(strData.length() > 15)
                {
                String accountNumber = strData.substring(0,16);
                String strAccountType = strData.substring(16, 19);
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
                			accountNumbers = accountNumbers + accountNumber+"~"+strAccountType+"~"+accStatus+":";
                			
                			 System.out.println("accountNumbers 1:"+accountNumbers);
                		}
	                }
                }
            }
            }
            
            System.out.println("accountNumbers 2:"+accountNumbers);
        }
        catch(Exception ex)
        {
        	ex.printStackTrace();
			//Logger.log("Error in getPropertyValue() : modifyPvtDataField125 : " + modifyPvtDataField125, "Integartion.java", "Integration", ex, Logger.CRITICAL);
        }
        return accountNumbers;
	}
}
