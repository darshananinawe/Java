package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;


public class Loyalty implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Loyalty(){

		repository = new SQLRepository();
	}
	
	
	public int addTxnLoyaltyDtls(ArrayList loyaltyDtls)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)loyaltyDtls.get(1));
		
		try
		{
			insQry.append(" INSERT INTO TxnLoyaltyDtls (					");
			insQry.append("		rgtn,										");//0
			insQry.append("		sendGroupId,								");//1
			insQry.append("		sendUserId,									");//2
			insQry.append("		sendLoginId,								");//3
			insQry.append("		sendRoleId,									");//4
			insQry.append("		loyaltyPts,									");//5
			insQry.append("		claimType,									");//6
			insQry.append("		custCategory,								");//7
			insQry.append("		currencyWorth,								");//8
			insQry.append("		sendAmount,									");//9
			insQry.append("		recvAmount,									");//10
			insQry.append("		countryCode,								");//11
			insQry.append("		currencyCode,								");//12
			insQry.append("		comments,									");//13
			insQry.append("		isActive,									");//14
			insQry.append("     createdBy,									");//15
			insQry.append("     createdDate,								");
			insQry.append("     updatedBy,									");//16
			insQry.append("     updatedDate,								");
			insQry.append("     loyaltyType,								");//17
			insQry.append("     createdUlId) VALUES (	                    ");//18
			insQry.append("     ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, " + currentdatetime +",?," + currentdatetime +",?, ?)  ");
			
			params.add((String)loyaltyDtls.get(0));//rgtn
			paramTypes.add(0);			
			params.add((String)loyaltyDtls.get(1));//sendGroupId
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(2)); //sendUserId
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(3));//sendLoginId
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(4));//sendRoleId
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(5));//loyaltyPts
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(6));//claimType
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(7));//custCategory
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(8));//currencyWorth
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(9));//sendAmount
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(10));//recvAmount
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(11));//countryCode
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(12));//currencyCode
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(13));//comments
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(14));//isActive
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(15));//createdBy
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(16));//updatedBy
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(17));//loyaltyType
			paramTypes.add(0);
			params.add((String)loyaltyDtls.get(18));//createdUlId
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)loyaltyDtls.get(1));
				Logger.log("addTxnLoyaltyDtls params : " + params +"\n insertResult : " + insertResult + "\n groupID : "+(String)loyaltyDtls.get(1), "Loyalty.java", "Loyalty", null, Logger.INFO,(String)loyaltyDtls.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addTxnLoyaltyDtls inner", "Loyalty.java", "Loyalty", t, Logger.CRITICAL, (String)loyaltyDtls.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTxnLoyaltyDtls", "Loyalty.java", "Loyalty", t, Logger.CRITICAL, (String)loyaltyDtls.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public ArrayList getLoyaltyType(String groupId,String loginId,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" select category,currencyWorth,Rank ");
		query.append(" from loyaltyCategory        		  ");
		query.append(" where groupId = ?            	  ");
		query.append(" and userId = ?                	  ");
		query.append(" and isActive = ?              	  ");	
	
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add("Y");
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId );
			Logger.log(" getLoyaltyType params : " + params + "\n result : "+result.size(), "Loyalty.java", "Loyalty", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getLoyaltyType", "Loyalty.java", "Loyalty", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
	
		return result;
	}
	
	public ArrayList getDetailsRewards(String groupId,String userId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		query.append(" select b.txnRefNo,								");
		query.append(" a.rgtn,                                          ");
		query.append(" c.firstName,                                     ");
		query.append(" c.lastName,                                      ");
		query.append(" a.sendAmount,                                    ");
		query.append(" CONVERT(varchar, a.updatedDate, 106),			");
		query.append(" a.loyaltyPts,                                    ");
		query.append(" a.claimType,                                     ");
		query.append(" a.comments,                                      ");
		query.append(" a.loyaltyType ,                                  ");
		query.append(" CONVERT(varchar, a.expirydate, 106)				");
		query.append(" from TxnLoyaltyDtls a  LEFT JOIN transactions b  ");
		query.append(" on (a.rgtn=b.rgtn and                            ");
		query.append(" a.sendLoginId=b.sendLoginId                      ");
		query.append(" and a.sendUserId=b.sendUserId) ,                 ");
		query.append(" Sender c                                         ");
		query.append(" where a.sendLoginId=c.loginId                    ");
		query.append(" and a.sendUserId=c.userId                        ");
		query.append(" and a.sendGroupId =?		                        ");
		query.append(" AND a.sendUserId = ?								");
		query.append(" and a.sendLoginId = ?            				");
		query.append(" AND a.canReedem='Y'                              ");


		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, groupId);
			Logger.log(" getDetailsRewards params : " + params + "\n result : "+result.size(), "Loyalty.java", "Loyalty", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDetailsRewards", "Loyalty.java", "Loyalty", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getTotalBalancePoints(String groupId,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append("	SELECT 											");
		query.append("  ISNULL(SUM(Cr), 0) AS Credit,					");//0
		query.append("  ISNULL(SUM(De), 0) AS Debit,					");//1
		query.append("  ISNULL(SUM(CR), 0) - ISNULL(SUM(De), 0) AS BAL	");//2
		query.append("  FROM (SELECT									");//3
		query.append("  CASE											");
		query.append("    WHEN A.claimType = 'C' THEN SUM(loyaltyPts)	");
		query.append("  END CR,											");
		query.append("  CASE											");
		query.append("    WHEN A.claimType = 'D' THEN SUM(loyaltyPts)	");
		query.append("  END De											");	
		query.append("  FROM TxnLoyaltyDtls A,							");	
		query.append("     Sender B										");
		query.append("	WHERE A.sendGroupId = B.groupId					");		
		//query.append("	AND A.sendLoginId = B.loginId					");		
		query.append("	AND A.sendUserId = B.userId						");		
		query.append("	AND A.sendGroupId = ?							");		
		query.append("	AND A.sendUserId = ?							");		
		query.append("	AND A.canReedem = 'Y'							");		
		query.append("	AND A.isActive  = 'Y'							");		
		query.append("	GROUP BY claimType,								");		
		query.append("         custCategory) AS C						");		
	
		params.add(groupId);
		paramTypes.add(0);
		
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(" getTotalBalancePoints query : " + query + "\n params : " + params + "\n result : " + result.size(), "Loyalty.java", "Loyalty", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getTotalBalancePoints", "Loyalty.java", "Loyalty", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}
	
		return result;
	}
	
	
	public ArrayList getTotalLoyaltyTransactionDetails(String groupId,String loginId,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT										");			
		query.append("   Cr Credit,                                 ");
		query.append("   De AS Debit,                               ");
		query.append("   CR - De AS BAL,                            ");
		query.append("   CG 'CreditGOLD',                           ");
		query.append("   DG 'DebitGOLD',                            ");
		query.append("   CG - DG AS BALGOLD,                        ");
		query.append("   (SELECT TOP 1                              ");
		query.append("     currencyWorth                            ");
		query.append("   FROM TxnLoyaltyDtls                        ");
		query.append("   WHERE custCategory = 'G')                  ");
		query.append("   AS GCW,                                    ");
		query.append("   CS 'CreditSilver',                         ");
		query.append("   DS 'DebitSilver',                          ");
		query.append("   CS - DS AS BalSilver,                      ");
		query.append("   (SELECT TOP 1                              ");
		query.append("     currencyWorth                            ");
		query.append("   FROM TxnLoyaltyDtls                        ");
		query.append("   WHERE custCategory = 'S')                  ");
		query.append("   AS SCW,                                    ");
		query.append("   CB AS 'CreditBronze',                      ");
		query.append("   DB AS 'DebitBronze',                       ");
		query.append("   CB - DB AS BalBronze,                      ");
		query.append("   (SELECT TOP 1                              ");
		query.append("     currencyWorth                            ");
		query.append("   FROM TxnLoyaltyDtls                        ");
		query.append("   WHERE custCategory = 'B')                  ");
		query.append("   AS BCW,                                    ");
		query.append("   CN 'CreditNormal',                         ");
		query.append("   DN 'DebitNormal',                          ");
		query.append("   CN - DN AS BALNORMAL,                      ");
		query.append("   (SELECT TOP 1                              ");
		query.append("     currencyWorth                            ");
		query.append("   FROM TxnLoyaltyDtls                        ");
		query.append("   WHERE custCategory = 'N')                  ");
		query.append("   AS NCW                                     ");
		query.append(" FROM (SELECT                                 ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'C' THEN loyaltyPts   ");
		query.append("   END), 0) AS Cr,                            ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'D' THEN loyaltyPts   ");
		query.append("   END), 0) AS De,                            ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'C' AND               ");
		query.append("       A.custCategory = 'N' THEN loyaltyPts   ");
		query.append("   END), 0) CN,                               ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'D' AND               ");
		query.append("       A.custCategory = 'N' THEN loyaltyPts   ");
		query.append("   END), 0) DN,                               ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'C' AND               ");
		query.append("       A.custCategory = 'G' THEN loyaltyPts   ");
		query.append("   END), 0) CG,                               ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'D' AND               ");
		query.append("       A.custCategory = 'G' THEN loyaltyPts   ");
		query.append("   END), 0) DG,                               ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'C' AND               ");
		query.append("       A.custCategory = 'S' THEN loyaltyPts   ");
		query.append("   END), 0) CS,                               ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'D' AND               ");
		query.append("       A.custCategory = 'S' THEN loyaltyPts   ");
		query.append("   END), 0) DS,                               ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'C' AND               ");
		query.append("       A.custCategory = 'B' THEN loyaltyPts   ");
		query.append("   END), 0) CB,                               ");
		query.append("   ISNULL(SUM(CASE                            ");
		query.append("     WHEN A.claimType = 'D' AND               ");
		query.append("       A.custCategory = 'B' THEN loyaltyPts   ");
		query.append("   END), 0) DB                                ");
		query.append("                                              ");
		query.append(" FROM TxnLoyaltyDtls A,                       ");
		query.append("      Sender B                                ");
		query.append(" WHERE A.sendGroupId = B.groupId              ");
		//query.append(" AND A.sendLoginId = B.loginId                ");
		query.append(" AND A.sendUserId = B.userId                  ");
		query.append(" AND A.sendGroupId = ?                    	");
		query.append(" AND A.sendUserId = ?              			");
		query.append(" AND A.canReedem = 'Y'                        ");
		query.append(" GROUP BY claimType) AS C                     ");
	
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
	
	try
	{
		result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		Logger.log(" getTotalTransactionDetails query : " + query + "\n params : " + params + "\n result : " + result.size(), "Loyalty.java", "Loyalty", null, Logger.INFO);
	}
	catch(Throwable t)
	{			 
		Logger.log("Error in getSenderKYCDetails", "Loyalty.java", "Loyalty", t, Logger.CRITICAL);
	}
	finally
	{
		params     = null;
		paramTypes = null;
		query = null;
	}

	return result;
}
	
	public String getCategeryWiseLoyalyValues(ArrayList valueData)
	{
		String reedemPoints  = (String)valueData.get(1);
		String finalValues = "", earnedPoints = "", GCW = "", BCW = "", SCW = "", NCW = "";
		
		double extraRupees = 0.0, goldPoints = 0.0, silverPoints = 0.0, bronzePoints = 0.0, normalPoints = 0.0;
		double goldWorth = 2.0, silverWorth = 1.50, bronzeWorth = 1.25, normalWorth = 1.0, pointDivisible = 10.0;
	
		ArrayList txnTotalDataDetails	 = new ArrayList();
		
		String groupId = (String)valueData.get(0);
		
		try
		{
			txnTotalDataDetails = getTotalLoyaltyTransactionDetails((String)valueData.get(0),(String)valueData.get(2),(String)valueData.get(3));
			
			Logger.log(" txnTotalDataDetails : " + txnTotalDataDetails.size(), "Loyalty.java", "Loyalty", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log(" Error in getTotalTransactionDetails : " + t, "Loyalty.java", "Loyalty", null, Logger.CRITICAL, groupId);
		}
		
		try
		{
			if(txnTotalDataDetails != null && txnTotalDataDetails.size() > 0)
			{
				
				String[] temp = (String [])txnTotalDataDetails.get(0);
				try
				{
					goldPoints 	 = Double.parseDouble((temp[5]) == null ? "" : (temp[5]));
					silverPoints = Double.parseDouble((temp[9]) == null ? "" : (temp[9]));
					bronzePoints = Double.parseDouble((temp[13]) == null ? "" : (temp[13]));
					normalPoints = Double.parseDouble((temp[17]) == null ? "" : (temp[17]));
				}
				catch(Throwable t)
				{
					Logger.log(" Error in parsing category points : " + t, "Loyalty.java", "Loyalty", null, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" goldPoints : " + goldPoints + "\n silverPoints : " + silverPoints + "\n bronzePoints : " + bronzePoints + "\n normalPoints : " + normalPoints, "Loyalty.java", "Loyalty", null, Logger.INFO, groupId);
				
				earnedPoints = (temp[2]) == null ? "0" : (temp[2]);
				
				Logger.log(" earnedPoints : " + earnedPoints , "Loyalty.java", "Loyalty", null, Logger.INFO, groupId);
				
				GCW = (temp[6])  == null ? "0" : (temp[6]);
				BCW = (temp[14]) == null ? "0" : (temp[14]);
				SCW = (temp[10]) == null ? "0" : (temp[10]);
				NCW = (temp[18]) == null ? "0" : (temp[18]);
				
				Logger.log(" GCW : " + GCW + "\n BCW : " + BCW + "\n SCW : " + SCW + "\n NCW : " + NCW , "Loyalty.java", "Loyalty", null, Logger.INFO, groupId);
				
				double totalRedeemPoints = Double.parseDouble(reedemPoints);
				double totalEarnPoints   = Double.parseDouble(earnedPoints);
				
				try
				{
					goldWorth   = Double.parseDouble(GCW);
					silverWorth = Double.parseDouble(SCW);
					bronzeWorth = Double.parseDouble(BCW);
					normalWorth = Double.parseDouble(NCW);
				}
				catch(Throwable t)
				{
					Logger.log(" Error in parsing worth points : " + t, "Loyalty.java", "Loyalty", null, Logger.CRITICAL, groupId);
				}
				
				Logger.log(" goldWorth : " + goldWorth + "\n silverWorth : " + silverWorth + "\n bronzeWorth : " + bronzeWorth + "\n normalWorth : " + normalWorth + "\n totalRedeemPoints : " + totalRedeemPoints + "\n totalEarnPoints : " + totalEarnPoints, "Loyalty.java", "Loyalty", null, Logger.INFO, groupId);
				
				if(totalEarnPoints >= Double.parseDouble(reedemPoints))
				{
					if(goldPoints > 0 && totalRedeemPoints > 0)
					{
						if(totalRedeemPoints > goldPoints)
						{
							extraRupees = extraRupees + ((goldPoints /pointDivisible) * goldWorth);
							totalRedeemPoints = totalRedeemPoints - goldPoints;
							finalValues = finalValues + "G~"+goldPoints+"~"+goldWorth+"|";
						}
						else
						{
							extraRupees = extraRupees + ((totalRedeemPoints /pointDivisible) * goldWorth);
							finalValues = finalValues + "G~"+totalRedeemPoints+"~"+goldWorth+"|";
							totalRedeemPoints = 0.0;
						}
					}
					else
					{
						finalValues = finalValues + "G~"+0+"~"+goldWorth+"|";
					}
	
					if(silverPoints > 0 && totalRedeemPoints > 0)
					{
						if(totalRedeemPoints > silverPoints)
						{
							extraRupees = extraRupees + ((silverPoints /pointDivisible) * silverWorth);
							totalRedeemPoints = totalRedeemPoints - silverPoints;
							finalValues = finalValues + "S~"+silverPoints+"~"+silverWorth+"|";
						}
						else
						{
							extraRupees = extraRupees + ((totalRedeemPoints /pointDivisible) * silverWorth);
							finalValues = finalValues + "S~"+totalRedeemPoints+"~"+silverWorth+"|";
							totalRedeemPoints = 0.0;
						}
					}
					else
					{
						finalValues = finalValues + "S~"+0+"~"+silverWorth+"|";
					}
	
					if(bronzePoints > 0 && totalRedeemPoints > 0)
					{
						if(totalRedeemPoints > bronzePoints)
						{
							extraRupees = extraRupees + ((bronzePoints /pointDivisible) * bronzeWorth);
							totalRedeemPoints = totalRedeemPoints - bronzePoints;
							finalValues = finalValues + "B~"+bronzePoints+"~"+bronzeWorth+"|";
						}
						else
						{
							extraRupees = extraRupees + ((totalRedeemPoints /pointDivisible) * bronzeWorth);
							finalValues = finalValues + "B~"+totalRedeemPoints+"~"+bronzeWorth+"|";
							totalRedeemPoints = 0.0;
						}
					}
					else
					{
						finalValues = finalValues + "B~"+0+"~"+bronzeWorth+"|";
					}
	
					if(normalPoints > 0 && totalRedeemPoints > 0)
					{
						if(totalRedeemPoints > normalPoints)
						{
							extraRupees = extraRupees + ((normalPoints /pointDivisible) * normalWorth);
							totalRedeemPoints = totalRedeemPoints - normalPoints;
							finalValues = finalValues + "N~"+normalPoints+"~"+normalWorth+"|";
						}
						else
						{
							extraRupees = extraRupees + ((totalRedeemPoints /pointDivisible) * normalWorth);
							finalValues = finalValues + "N~"+totalRedeemPoints+"~"+normalWorth+"|";
							totalRedeemPoints = 0.0;
						}
					}
					else
					{
						finalValues = finalValues + "N~"+0+"~"+normalWorth+"|";
					}
					
					DecimalFormat formatter = new DecimalFormat("#0.00");
					finalValues = finalValues +"extraRupees~"+ formatter.format(extraRupees);
				}
				else
				{
					finalValues = "0";
					Logger.log(" IN ELSE finalValues : " + finalValues, "Loyalty.java", "Loyalty", null, Logger.INFO, groupId);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log(" Error in parsing data : " + t, "Loyalty.java", "Loyalty", null, Logger.CRITICAL, groupId);
		}
		
		Logger.log(" earnedPoints : " + earnedPoints + "\n GCW : " + GCW + "\n BCW : " + BCW + "\n SCW : " + SCW + "\n NCW : " + NCW + "\n goldPoints : " + goldPoints + "\n silverPoints : " + silverPoints + "\n bronzePoints : " + bronzePoints + "\n normalPoints : " + normalPoints + "\n finalValues : " + finalValues, "Loyalty.java", "Loyalty", null, Logger.INFO, groupId);
		
		return finalValues;
	}
}
