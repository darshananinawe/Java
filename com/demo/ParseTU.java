package com.demo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.XmlParser;


public class ParseTU {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String myres = "LP08960278478                       ALL101872190       CAA+0000000000000000CADC 8894    CQ014Bhu                                                                             SING 101881484       CAA+0000000199907623CADA 8894    CQ014Bhu                                                                             ERS  101907466       SBA+0000000000000000CADA 8894    TSA01Bhu                                                                             SING 101861597       SBA+0000000000000000CADC 8894    PS001Bhu                                                                             SING 101861598       SBA+0000000000000000USDC 8894    PS001Bhu                                                                             SING 101861600       CAA+0000000004656408CADA 8894    CQ014Bhu                                                                             SING 101906119       SBA+0000000000391437CADA 8891    SV020Bhu                                                                             SING 101907122       SBA+0000000000005529CADA 8894    TSA01Bhu                                                                             SING ";
		
		String modifyPvtDataField125 = myres.substring(39, myres.length());
		
		//System.out.println("modifyPvtDataField125 :"+modifyPvtDataField125);
		
		String res = getAccountNumberDetails(modifyPvtDataField125);
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		
		String res1 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\r\n" + 
				"\r\n" + 
				"<response timestamp=\"20220826150105\">\r\n" + 
				"  <merchantid>dev337674357500184411</merchantid>\r\n" + 
				"  <account>internet</account>\r\n" + 
				"  <orderid>UK1W1338103</orderid>\r\n" + 
				"  <authcode>000105</authcode>\r\n" + 
				"  <result>00</result>\r\n" + 
				"  <cvnresult>U</cvnresult>\r\n" + 
				"  <avspostcoderesponse>U</avspostcoderesponse>\r\n" + 
				"  <avsaddressresponse>U</avsaddressresponse>\r\n" + 
				"  <batchid>1137011</batchid>\r\n" + 
				"  <message>AUTH CODE: 000105</message>\r\n" + 
				"  <pasref>16615224651482751</pasref>\r\n" + 
				"  <timetaken>0</timetaken>\r\n" + 
				"  <authtimetaken>0</authtimetaken>\r\n" + 
				"  <srd></srd>\r\n" + 
				"  <cardissuer>\r\n" + 
				"    <bank></bank>\r\n" + 
				"    <country></country>\r\n" + 
				"    <countrycode></countrycode>\r\n" + 
				"    <region></region>\r\n" + 
				"  </cardissuer>\r\n" + 
				"  <sha1hash>24216c1131c2d2584acc6d5a0490c36ba39172d9</sha1hash>\r\n" + 
				"</response>";
		
		 //parsedResponse = parseIMPSResponse(res1,"IUK");
		 
		 //System.out.println("parsedResponse :"+parsedResponse);
		 

		String result = "";
		
		if(null != parsedResponse && parsedResponse.size() > 0)
		{
			result = parsedResponse.get("result") == null ? ""  : parsedResponse.get("result").trim();				
		}
		 
		
		//System.out.println("result :"+result);
		//System.out.println("res :"+res);
		
		ArrayList fircoData  = new ArrayList();
		
		fircoData.add("1234");
		fircoData.add("12");
		fircoData.add("125");
		fircoData.add("43");
		fircoData.add("34");
		fircoData.add("34444");
		fircoData.add("1243534");
		fircoData.add("ert");
		fircoData.add("555");
		fircoData.add("666");
		
		int fileno = 0;
		int counter= 5;
		
		int count = 0 ; String filename = "";
	    for (int i = 0; i < fircoData.size(); i=i+counter) // loop to 105 times
	    {
	    	 filename = "text" +""+ (fileno+1); 
	    	//System.out.println("routing"+i);
	       
	    		if(i != 0)
	    			fircoData.add(0,fircoData.get(0));
	    		
	               

	           // System.out.println("my file genarated successfully !"+filename);
	           // if(count == counter)
	               // count = 0;
	       
	    }
		
		//System.out.println(fircoData.size());
	    res = "<object>\r\n" + 
	    		"		<UniqueID>000000035308</UniqueID>\r\n" + 
	    		"		<AMLBureau>Y</AMLBureau>\r\n" + 
	    		"		<AMLDirserv>\r\n" + 
	    		"		</AMLDirserv>\r\n" + 
	    		"		<BureauHit>Y</BureauHit>\r\n" + 
	    		"		<FraudFlag>N</FraudFlag>\r\n" + 
	    		"		<LastName>Y</LastName>\r\n" + 
	    		"		<FirstName>P</FirstName>\r\n" + 
	    		"		<MiddleName>X</MiddleName>\r\n" + 
	    		"		<Civic>Y</Civic>\r\n" + 
	    		"		<Street>Y</Street>\r\n" + 
	    		"		<Apt>Y</Apt>\r\n" + 
	    		"		<City>Y</City>\r\n" + 
	    		"		<Prov>Y</Prov>\r\n" + 
	    		"		<Postal>Y</Postal>\r\n" + 
	    		"		<Telephone>M</Telephone>\r\n" + 
	    		"		<DOB>Y</DOB>\r\n" + 
	    		"		<SIN>Y</SIN>\r\n" + 
	    		"		<AMLLastName>\r\n" + 
	    		"		</AMLLastName>\r\n" + 
	    		"		<AMLFirstName>CLAUDIO </AMLFirstName>\r\n" + 
	    		"		<AMLMiddleName>KAREEM </AMLMiddleName>\r\n" + 
	    		"		<AMLCity>\r\n" + 
	    		"		</AMLCity>\r\n" + 
	    		"		</object>";
		
	    HashMap<String, String> newMap = new HashMap<>();
	    Map<String, String> resultHM = new HashMap<String, String>();
	    
	    String amlBureau = "",eBVS = "";
		try 
		{
			//newMap = convertXMLToHashMap(res, "ICA", "object");
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		}
		
		//System.out.println("newMap :"+newMap);
	
		resultHM.putAll(newMap);
		
		//System.out.println("resultHM :"+resultHM);
		
		if(null != resultHM.get("AMLBureau"))
		{
			amlBureau = resultHM.get("AMLBureau");
		}
		
		if(",Y,R,".contains("," + amlBureau + ","))
		{
			eBVS = "Pass";
		}
		else
		{
			eBVS = "fail";
		}
		//truncate(truncate(<SourceName>,31)<Space>(",CANADA",8),40)
		String sourceName = "BANK OF MONTREAL M/C                    ",accno = ",CANADA",priIdNo = "";
		
		if(sourceName.length() > 30)
			sourceName = sourceName.substring(0, 31);
		
		if(accno.length() > 7)
			accno = accno.substring(0, 8);
		
		 priIdNo = (sourceName+" "+accno);
		 
		if(priIdNo.length() > 49)
			priIdNo = priIdNo.substring(0, 40);
		
		//System.out.println(priIdNo);
		
		//System.out.println(",FER,SPOTONE,SPOTTWO,SPOTTHREE".split(",")[1]);
		
		String sRes= "{\"Authentication\":{\"Status\":\"PasswordHasExpired\",\"Token\":\"9d486bda-c4cf-40aa-8382-c97a62a13d23\"},\"ContextData\":[{\"Key\":\"ExamDetails\",\"Value\":\"<ExamDetails xmlns:xsd=\\\"http://www.w3.org/2001/XMLSchema\\\" xmlns:xsi=\\\"http://www.w3.org/2001/XMLSchema-instance\\\" Title=\\\"IDA\\\" Language=\\\"en-CA\\\" MatchKeyId=\\\"6430088\\\" ErrorGeneratingQA=\\\"false\\\" TimeTakenToAnswer=\\\"\\\"><Questions><Question Id=\\\"58bb153a-82ac-4321-af12-ff76bbd8f820\\\" QuestionId=\\\"Q1021\\\" Text=\\\"With which TD-Canada Trust branch location do you have an active personal or home equity line of credit?\\\" Type=\\\"MultipleChoicesSingleAnswer\\\" IsDummy=\\\"0\\\" IsQuestionTextHasListTypeDataElement=\\\"false\\\" ListAnswerIndex=\\\"0\\\" ExpirationTime=\\\"01:00\\\" TimeTakenToAnswer=\\\"\\\"><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">150 SANDALWOOD PARKWAY E</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">417 WELLINGTON STREET</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">443 SPADINA RD</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">490 RIVERBEND SQUARE</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">NONE OF THE ABOVE</Answer></Question><Question Id=\\\"324ef54c-8aae-4401-be2e-5351627bdd64\\\" QuestionId=\\\"Q2035\\\" Text=\\\"From the following list, select your previous address\\\" Type=\\\"MultipleChoicesSingleAnswer\\\" IsDummy=\\\"0\\\" IsQuestionTextHasListTypeDataElement=\\\"false\\\" ListAnswerIndex=\\\"0\\\" ExpirationTime=\\\"01:00\\\" TimeTakenToAnswer=\\\"\\\"><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">238 ELDERBERRY</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">27 ATLANTIC</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">407 ASHLEY</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">6 FEATHER REED</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">NONE OF THE ABOVE</Answer></Question><Question Id=\\\"1b225c3c-ac60-4bf5-94eb-f7dcead4c564\\\" QuestionId=\\\"Q389\\\" Text=\\\"In 2019, which of the following vehicles did you finance, lease, or use as security for a loan?\\\" Type=\\\"MultipleChoicesSingleAnswer\\\" IsDummy=\\\"0\\\" IsQuestionTextHasListTypeDataElement=\\\"false\\\" ListAnswerIndex=\\\"0\\\" ExpirationTime=\\\"01:00\\\" TimeTakenToAnswer=\\\"\\\"><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">ACURA MDX</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">BMW X3 XDRIVE30I</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">LEXUS RX 5DR 4X4</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">SUZUKI WAGON R+ 5DR HATCHBACK</Answer><Answer IsSelected=\\\"false\\\" CorrectAnswer=\\\"false\\\">NONE OF THE ABOVE</Answer></Question></Questions></ExamDetails>\"},{\"Key\":\"Language\",\"Value\":\"en-CA\"},{\"Key\":\"TUAdditionalData\",\"Value\":\"<TUAdditionalData>\\r\\n<ReferenceID/>\\r\\n<EBVSID>Pass</EBVSID>\\r\\n<Alerts>Low</Alerts>\\r\\n</TUAdditionalData>\\r\\n\"},{\"Key\":\"ApplicationId\",\"Value\":\"18094563\"}],\"ErrorInfo\":null,\"ExceptionInfo\":null,\"ResponseInfo\":{\"ApplicationId\":18094563,\"CurrentQueue\":\"TUCAN_IDM_IDA_AGLib__IDAuthentication\",\"SolutionSetInstanceId\":\"a3aa4dbd-10ab-4e82-b4f7-3aba5a1d7f3f\"},\"Status\":\"Success\"}";
		
		if(null != sRes && !"".equals(sRes))
		{
			try 
			{
				//resultHM = parseTUResponse(sRes,"ICA");
			} 
			catch (Exception e) 
			{
				e.printStackTrace();
			}
		}
		
		String accBalApi = "-1991299";
		BigDecimal accBal = new BigDecimal("0");
		BigDecimal dividend = new BigDecimal("100");
		BigDecimal minAmount = new BigDecimal("4560.30");
		
		try
		{
			if(null != accBalApi && !"".equals(accBalApi))
			{
				accBal = new BigDecimal(accBalApi);
				accBal = accBal.divide(dividend,2,0);
			}
		}
		catch(Throwable t)
		{
			t.printStackTrace();
		}
		
		System.out.println("accBal :"+accBal);
		
		System.out.println(accBal.compareTo(minAmount));
		
		if (minAmount.compareTo(BigDecimal.ZERO) > 0 && accBal.compareTo(minAmount) > 0)
		{
			System.out.println("inside min amt");
		}	
		else
			System.out.println("else part of min amt");
		
		String disbResult = "1~~";
		
		String cdciDisbStatus = disbResult.split("~")[0];
		String cdciActCode = disbResult.split("~")[1];
		
		System.out.println("cdciDisbStatus :"+cdciDisbStatus);
		System.out.println("cdciActCode :"+cdciActCode);
	}
	
	
	public static String getAccountNumberDetails(String modifyPvtDataField125)
	{
		String accountNumbers = "";
	  	ArrayList<String> lstData = new ArrayList<String>();
        try
        {
            String [] array = modifyPvtDataField125.split("(?<=\\G.{139})") ;
            
            String aa = ",CQ014,CQ015,CQ010,CQ011,PS001,PS002,SV020,SV021,CQ018,CQ019,CQ020,CQ021";
       
            //System.out.println(java.util.Arrays.toString(array));
            for(int i=0; i < array.length ; i++)
            {
                String strData = array[i];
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
	                	
	                		if(aa.indexOf(accSchemeCode) > -1 )
	                		{
	                			accountNumbers = accountNumbers + accountNumber+"~"+strAccountType+"~"+accStatus+":";
	                		}
	                }
                }
            }
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
        }
        return accountNumbers;
	}
	
	private static HashMap<String, String> parseIMPSResponse(String xmlString ,String groupId)
	{
		HashMap<String, String> values = new HashMap<>();
		 Document xml = RGUtil.convertStringToDocument(xmlString,groupId);
	        Node user = xml.getFirstChild();
	        NodeList childs = user.getChildNodes();
	        Node child;
	        for (int i = 0; i < childs.getLength(); i++) {
	            child = childs.item(i);
	            values.put(child.getNodeName(), child.getTextContent());
	        }
		return values;
	}
	public static HashMap<String, String> convertXMLToHashMap(String xmlString, String groupId,String tagName) throws Exception {

        HashMap<String, String> respMap = new HashMap<String, String>();
        
        //System.out.println("xmlString :"+xmlString);
        try
        {
        	
        	HashMap<String, Object> xmlMap = new XmlParser().parseXML(xmlString);

        	
        	if(null != xmlMap && xmlMap.size() > 0)
        	{
        		if("object".equals(tagName)) //RIBsession
    			{
    				HashMap<String,Object> xml =  (HashMap<String,Object>)xmlMap.get("object");
    				
    				String AMLBureau = (String)xml.get("AMLBureau");
					
					respMap.put("AMLBureau", AMLBureau);
					
					String UniqueID = (String)xml.get("UniqueID");
					
					respMap.put("UniqueID", UniqueID);
    				
					HashMap<String,Object> RecordKepping =  (HashMap<String,Object>)xml.get("RecordKepping");
					HashMap<String,Object> item0 =  (HashMap<String,Object>)RecordKepping.get("item0");
					HashMap<String,Object> item1 =  (HashMap<String,Object>)RecordKepping.get("item1");
					
					respMap.put("01SourceName", (String)item0.get("SourceName"));
					respMap.put("01AccountNumber", (String)item0.get("AccountNumber"));
					respMap.put("01Type", (String)item0.get("Type"));

					
					respMap.put("02SourceName", (String)item1.get("SourceName"));
					respMap.put("02AccountNumber", (String)item1.get("AccountNumber"));
					respMap.put("02Type", (String)item1.get("Type"));
					
        		}
        		
        		System.out.println("respMap :"+respMap);
        	}
	    }
	    catch(Throwable t)
		{
	    	t.printStackTrace();
		}
	
	    return respMap;
	
	}
	
	private static Map<String, String> parseTUResponse(String jsonString ,String groupId)
	{
		//com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(jsonString);
		Map<String,String> responseHm = readJSONRequestData(reqData);	
		
		if(null != responseHm && responseHm.size() > 0)
		{
			String contextData = responseHm.get("ContextData");
			
			if(null != contextData)
			{
				try 
				{
					JSONArray ary = new JSONArray(contextData);
					
					for (int i = 0; i < ary.length(); i++) 
					{
					    JSONObject jsonobject = ary.getJSONObject(i);
					    String key = jsonobject.getString("Key");
					    String value = jsonobject.getString("Value");
					    responseHm.put(key, value);
					}
				} 
				catch (JSONException t) 
				{
					t.printStackTrace();
					//Logger.log("Error while calling parseTUResponse", "API_Integrations.java", "TU_Integrations", t, Logger.CRITICAL, groupId);
				}
			}
		}
		
		if(null != responseHm.get("ResponseInfo") && !"".equals(responseHm.get("ResponseInfo")))
		{
			reqData = new ArrayList<String>();
			reqData.add(responseHm.get("ResponseInfo"));
			Map<String,String> responseHmNew = readJSONRequestData(reqData);	
			responseHm.putAll(responseHmNew);
		}
		
		return responseHm;
	}
	
	public static HashMap readJSONRequestData(ArrayList reqData)
	{
		HashMap requestDataHm	= new HashMap();

		JSONObject jsonPacket =null;

	 	try
	 	{
	 		if(null != reqData && !reqData.isEmpty())
	 		{
	 			if(null != reqData.get(0) && !((String)reqData.get(0)).isEmpty())
	 			{
			 		jsonPacket = new JSONObject((String)reqData.get(0));
			 		 	
					if(jsonPacket != null)
					{		
						java.util.Iterator itr = jsonPacket.keys();
						
						while(itr.hasNext())
						{
							String tmpKey = (String)itr.next();
							String jPacket= (String) jsonPacket.get(tmpKey).toString();
									
							requestDataHm.put(tmpKey, jPacket.replaceAll("\\s+", " ").trim());
						}
					}
	 			}
	 		}
		}
	 	catch(Exception e)
		{
	 		e.printStackTrace();
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL, (String)reqData.get(4));
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}

}
