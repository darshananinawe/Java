package com.api.remitGuru.component.util;

import java.util.ArrayList;
import com.api.remitGuru.web.controller.GroupController;

public class MatchKeywordForCompliance {

com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();

public ArrayList getSanctionKeywordsToMatchLst(String groupId,String customerType)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer selQry				= new StringBuffer();
	ArrayList keyWordLst			= new ArrayList();
	
	try
	{	
		selQry.append(" SELECT keyWord from keyWordMaster 			"); 
		selQry.append(" WHERE  groupid = ? 							");
		selQry.append(" AND  customerType = ? 						");
		selQry.append(" AND isActive = 'Y' AND recordStatus = 'A' 	");
  
		params.add(groupId); // groupid
		paramTypes.add(0);
		params.add(customerType); // customerType
		paramTypes.add(0);
		 
		keyWordLst = repository.getRepositoryItems(selQry, params, paramTypes,groupId);	
		Logger.log("31 getSanctionKeywordsToMatchLst selQry: " + selQry + " params : " + params + " keyWordLst : " + keyWordLst.size(), "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
		
	}
	catch(Throwable t)
	{
		Logger.log("Exception in getSanctionKeywordsToMatchLst outer ", "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", t, Logger.CRITICAL);
	}
	finally
	{
		params 		= null;
		paramTypes 	= null;
		selQry 		= null;
	}
 
	return keyWordLst;
}

public ArrayList getTxnDataLst(String groupId, String rgtn)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer selQry				= new StringBuffer();
	ArrayList txnDtls			= new ArrayList();
	
	try
	{	 
		selQry.append(" SELECT 										"); // 
		selQry.append("   s.customerType 	                       	"); //0 
		selQry.append("   , r.receiverType                       	"); //1 
		selQry.append("   , s.firstname                          	"); //2 	//Fname Or Company Name
		selQry.append("   , s.middlename                         	"); //3 
		selQry.append("   , s.lastname                           	"); //4 
		selQry.append("   , s.address1                             	"); //5 
		selQry.append("   , s.address2                             	"); //6 
		selQry.append("   , s.state                                 "); //7 	??statecode or name?
		selQry.append("   , s.city                                  "); //8 
		selQry.append("   , s.zip                              		"); //9 
		selQry.append("   , s.countryCode                        	"); //10 
		selQry.append("   , cui.economicActivity                    "); //11 
		selQry.append("   , t.purposeDesc                     		"); //12  
		selQry.append("   , r.firstName                          	"); //13 
		selQry.append("   , r.middleName                         	"); //14 
		selQry.append("   , r.lastName                           	"); //15 
		selQry.append("   , r.address1								"); //16
		selQry.append("   , r.address2                             	"); //17
		selQry.append("   , r.state                                 "); //18
		selQry.append("   , r.city                                  "); //19
		selQry.append("   , r.pinCode                              	"); //20 zipCode
		selQry.append("   , r.countryCode                        	"); //21
		selQry.append("   , t.recvAccNumber                         "); //22
		selQry.append("   , t.recvMicr                            	"); //23 iBan
		selQry.append("   , bnk.bankId                          	"); //24 bankCode
		selQry.append("   , bnk.bankName                          	"); //25
		selQry.append("   , t.recvBankBranch                        "); //26
		selQry.append("   , r.bankCity                          	"); //27
		selQry.append("   , r.bankState                         	"); //28
		
		selQry.append(" FROM                                    									");   
		selQry.append("   transactions t                       										");   
		selQry.append("   LEFT JOIN Bank bnk ON bnk.isActive = 'Y'  AND t.corrBankId = bnk.bankId	");   
		selQry.append("   , sender s                             									");   
		selQry.append("   LEFT JOIN companyuserinfo cui ON s.userId = cui.userId					");   
		selQry.append("   , Receiver r                            									");   
		selQry.append(" WHERE                                   									");   
		selQry.append("   t.sendGroupId = ?		                									");   
		selQry.append("   AND s.userId = t.sendUserId           									");   
		selQry.append("   AND r.userId = t.recvUserId           									");   
		selQry.append("   AND r.nickName = t.recvNickName       									");   
		selQry.append("   AND t.rgtn = ?				        									");    
		
		params.add(groupId); // groupid
		paramTypes.add(0);
		params.add(rgtn); //  rgtn
		paramTypes.add(0);
		 

	try 
		{
			txnDtls = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			Logger.log(" getTxnDataLst selQry: " + selQry + " params : " + params + " txnDtls : " + txnDtls.size(),  "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
		}
		catch (Throwable t) 
		{
			Logger.log("Exception in getTxnDataLst inner ", "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", t, Logger.CRITICAL);
		}
	}
	catch(Throwable t)
	{
		Logger.log("Exception in getTxnDataLst outer ", "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", t, Logger.CRITICAL);
	}
	finally
	{
		params 		= null;
		paramTypes 	= null;
		selQry 		= null;
	}
	
	RGUtil.decryptRowData(txnDtls,0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28);
	return txnDtls;
}

public int updateTxnKeywordMatchDtls(String groupId, String rgtn, String keywordValue)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer updQry 			= new StringBuffer();
	int updateResult 				= -1;

	try
	{
		updQry.append(" UPDATE	TransactionsAltDetails  SET			");
		updQry.append("		txnKeywordMatchPercentage	= ?			");
		updQry.append("		, UPDATEDBY		= '-7'					");
		updQry.append("		, UPDATEDDATE	= getdate()				");
		updQry.append(" WHERE										");
		updQry.append("	rgtn = ?									");

		params.add(keywordValue);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0); 

		updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);	
		Logger.log(" updQry : "+ updQry + " params: " + params + " updateResult: " + updateResult , "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO, groupId);
	}
	catch(Throwable t)
	{
		Logger.log("Error in updateTxnKeywordMatchDtls", "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", t, Logger.CRITICAL, groupId);
		updateResult = -1;
	}
	finally
	{
		updQry		= null;
		params		= null;
		paramTypes	= null;
	}
	
	return updateResult;
}

public String updateFinalMatchPercentage(String groupId, String rgtn)
{
	String finalMatchReturn	= "";
	double matchPercent	= 0.0;
	ArrayList keyWordLst	= new ArrayList();	
	ArrayList dataTobeMatch = new ArrayList();
	GroupController grpCntrl	= new GroupController();
	
	try{ 
		Logger.log("59" , "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
		double requiredMatchPerc = grpCntrl.getNameMatchPercentage(groupId); 
			
		Logger.log(" 64 requiredMatchPerc : "+ requiredMatchPerc , "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
			
			if(requiredMatchPerc > 0){	
				
				try { 
					dataTobeMatch = getTxnDataLst(groupId, rgtn);
				} catch (Throwable t) { 
					Logger.log(" 123 dataTobeMatch : "+ dataTobeMatch , "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
				} 

				String remitterType = "", benificiaryType = "";
				
				for (int x = 0; x < dataTobeMatch.size(); x++) {					
					String[] txnTemp = (String[]) dataTobeMatch.get(x);
					remitterType = txnTemp[0] == null ? "" : txnTemp[0]; 
					benificiaryType = txnTemp[1] == null ? "" : txnTemp[1]; 
				}	
				
				keyWordLst = getSanctionKeywordsToMatchLst(groupId, remitterType);
				
				Logger.log("70 keyWordLst : " + keyWordLst.size() + " dataTobeMatch : " + dataTobeMatch.size(), "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
				
				try{
					for(int i=0; i< keyWordLst.size() ; i++){	//master sanction keyword List	//from index 13 receiver details is started
						String[] temp = (String[]) keyWordLst.get(i);
						String keywordValueTobeMatch = temp[0] == null ? "" : temp[0]; 
						
						Logger.log("140 keywordValueTobeMatch : " + keywordValueTobeMatch, "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
						if (dataTobeMatch != null && !dataTobeMatch.isEmpty()) {
							String[] txnTemp1 = (String[]) dataTobeMatch.get(0);
							for (int j = 2; j < 13; j++) {	//data list tobe checked
								String valueTobeMatch = txnTemp1[j] == null ? "" : txnTemp1[j];
								// Logger.log("80 valueTobeMatch : " + valueTobeMatch, "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
								
								matchPercent = NameMatch.getMaxPercentMatch(valueTobeMatch , keywordValueTobeMatch);
								Logger.log("82 keywordValueTobeMatch : " + keywordValueTobeMatch + " valueTobeMatch : " + valueTobeMatch + " matchPercent : " + matchPercent, "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
								if(matchPercent  >= requiredMatchPerc){ 
									finalMatchReturn += keywordValueTobeMatch + " - " + matchPercent + "% ";
									//add keyword not value 
								}  
							}
						}
						Logger.log(" 166 finalMatchReturn : " + finalMatchReturn , "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
									
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Exception in outer: ", "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", t, Logger.CRITICAL);
				}
					
				keyWordLst = getSanctionKeywordsToMatchLst(groupId, benificiaryType);
				Logger.log("309 benificiaryType: " + benificiaryType + " keyWordLst.size() : " + keyWordLst.size(), "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
				try{
					for(int i=0; i< keyWordLst.size(); i++){	//master sanction keyword List 
						String[] temp = (String[]) keyWordLst.get(i);
						String keywordValueTobeMatch = temp[0] == null ? "" : temp[0]; 
						
						Logger.log("183 keywordValueTobeMatch : " + keywordValueTobeMatch, "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
						if (dataTobeMatch != null && !dataTobeMatch.isEmpty()) {
							String[] txnTemp1 = (String[]) dataTobeMatch.get(0);
							for (int j = 13; j < txnTemp1.length; j++) {	//data list tobe checked //from index 13 receiver details is started
								String valueTobeMatch = txnTemp1[j] == null ? "" : txnTemp1[j];
								// Logger.log("189 valueTobeMatch : " + valueTobeMatch, "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
								
								matchPercent = NameMatch.getMaxPercentMatch(valueTobeMatch , keywordValueTobeMatch);
								Logger.log("192 keywordValueTobeMatch : " + keywordValueTobeMatch + " valueTobeMatch : " + valueTobeMatch + " matchPercent : " + matchPercent, "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
								if(matchPercent  >= requiredMatchPerc){ 
									finalMatchReturn += keywordValueTobeMatch + " - " + matchPercent + "% ";
								}  
							}
						}
						Logger.log(" 198 finalMatchReturn : " + finalMatchReturn , "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Exception in outer: ", "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", t, Logger.CRITICAL);
				}
				
				try{
					Logger.log(" 339 finalMatchReturn : " + finalMatchReturn , "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
					if(null != finalMatchReturn && !"".equals(finalMatchReturn)){
						int rslt = updateTxnKeywordMatchDtls("ALN", rgtn, finalMatchReturn);
						Logger.log(" 253 rslt : " + rslt , "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Exception in updateTxnKeywordMatchDtls inner ", "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", t, Logger.CRITICAL);
				}
					
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Exception in nameMatch_ALN inner ", "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", t, Logger.CRITICAL);
		}
		Logger.log("\n 200 finalMatchReturn : " + finalMatchReturn, "MatchKeywordForCompliance.java", "MatchKeywordForCompliance", null, Logger.INFO);
		return finalMatchReturn;
}

}
