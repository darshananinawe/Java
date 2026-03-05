package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class WizzFinancialIntegrations implements Serializable{

SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public WizzFinancialIntegrations() {

		repository = new SQLRepository();
	}
	
	
	public boolean isCustomerValidationDataMatch(String relationship, String product, String category, String GroupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		boolean  mapped					= false;

		try
		{		
			selectQry.append("		select						"); //0
			 selectQry.append("		productCode,				"); //0
			 selectQry.append("		accountType,				"); //1
			 selectQry.append("		mappedCode					"); //2
			 selectQry.append(" FROM								");
			 selectQry.append("		customerTypeValidationMap 		");
			 selectQry.append(" WHERE							");
			 selectQry.append("		  accountType = ?			");
			 selectQry.append("		AND  productCode = ?		"); 
			 selectQry.append("		AND  mappedCode = ?			");
			 selectQry.append("		AND  isActive = 'Y'			");
			  
			params.add(relationship); 
			paramTypes.add(0);
			params.add(product); 
			paramTypes.add(0);	
			params.add(category); 
			paramTypes.add(0);	
			 
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,GroupId);
				Logger.log("isCustomerValidationDataMatch:"+selectQry +" params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
 				Logger.log("isCustomerValidationDataMatch ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
 
				if(result != null && result.size() > 0)
				{
					mapped = true;
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in isCustomerValidationDataMatch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, GroupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in outter catch isCustomerValidationDataMatch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,GroupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
			result 		= null;
		}
		
		return mapped;
	}
	
	public int updateSenderAccount(String groupId,String accountNo,String UserId,String isActive,String customerRelationship)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult		        = -1;	

		try 
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

			updQry.append(" UPDATE senderAccount SET 		");  	
			updQry.append("		isActive 	= ?	,			");  
			updQry.append("		updatedBy 		= ?,		");  
			updQry.append("		updatedUlId 	= ?,		");  
			updQry.append("		updatedDate		= GETDATE(), ");  
			updQry.append("		customerAccType 	= ?		 ");  
			updQry.append("	WHERE							");  
			updQry.append("		groupId  = ?				");  
 			updQry.append("	AND	accountNo = ?				");  
			
			params.add(isActive);  //isActive
			paramTypes.add(0);				
			params.add(UserId);  //updatedBy
			paramTypes.add(0);				
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  //updatedUlId
			paramTypes.add(0);	
			params.add(customerRelationship);  //customerAccType
			paramTypes.add(0);
			params.add(groupId);  //groupId
			paramTypes.add(0);				
			params.add(encDec.encryptE((accountNo).toUpperCase()));  //accountNo
			paramTypes.add(0);
				
			

			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);		
				Logger.log(" updateSenderAccount updQry :: "+updQry + "params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log(" updateSenderAccount updateResult : "+updateResult  , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateSenderAccount inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateSenderAccount outer catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}
		
		return updateResult;
	}
	
}
