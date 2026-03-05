package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class IFSCJobDaemon {
	
	SQLRepository repository = new RGUtil().getRepositoryObject();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callIFSCJob(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "IFSC_JOB");
		}
		catch(Exception e)
		{
			Logger.log("IFSC_JOB Exception in checking Daemon Status groupId : "+groupId, "IFSCJobDaemon.java", "IFSCJobDaemon", e, Logger.CRITICAL, groupId);
		}

		if(daemonResult != null && daemonResult.size() > 0)
		{
			for(int i=0; i < daemonResult.size(); i++)
			{
				String temp[] = (String [])daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("IFSC_JOB Daemon daemonStatus " + daemonStatus + " daemonIsActive " + daemonIsActive, "IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
			String path		= EnvProperties.getValue("CSV_FILE_PATH");	
			
			//path = path + today;
			
			/*FileReader reader = null;
			try
			{
				reader = new FileReader(path + "NEFTPROF_"+ today+".txt");
			} 
			catch (FileNotFoundException e) 
			{
				// TODO Auto-generated catch block
				Logger.log("Exception while reading file" + e, "IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.INFO, groupId);
			}*/
			try
			{
				File dir = new File(path + today);
				
				Logger.log("dir :" + dir, "IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.INFO, groupId);
				
				if (Files.exists(dir.toPath())) {
	            File[] files = dir.listFiles();
	            for (File file : files) {
	            	
	            	FileReader reader = null;
	    			try
	    			{
	    				reader = new FileReader(file);
	    			} 
	    			catch (FileNotFoundException e) 
	    			{
	    				// TODO Auto-generated catch block
	    				Logger.log("Exception while reading file" + e, "IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.CRITICAL, groupId);
	    			}
	    			
	            	BufferedReader bufferedReader = new BufferedReader(reader); 
	            	
	            	int i = 0;
	    			String txtValue = "";
	    			
	    			try 
	    			{
	    				while((txtValue = bufferedReader.readLine()) != null) 
	    				{
	    					i++;					
	    					
	    					String action = "", productType = "", ifscCode = "", bankCode = "", branchCode = "", bankName = "", branchName = "", cityName = "", address = "",
	    							micrCode = "", district = "", state = "", std = "", dateAndTime = "";

	    					if(!"".equals(txtValue) && txtValue.contains("|"))
	    					{
	    						try 
	    						{
	    							action	 		= txtValue.split("\\|")[0];		
	    							productType		= txtValue.split("\\|")[1];
	    							ifscCode	 	= txtValue.split("\\|")[2];
	    							bankCode		= txtValue.split("\\|")[3];
	    							branchCode		= txtValue.split("\\|")[4];
	    							bankName		= txtValue.split("\\|")[5];
	    							branchName	 	= txtValue.split("\\|")[6];
	    							cityName	    = txtValue.split("\\|")[7];
	    							address	        = txtValue.split("\\|")[8];
	    							micrCode	    = txtValue.split("\\|")[9];
	    							district		= txtValue.split("\\|")[10];
	    							state			= txtValue.split("\\|")[11];
	    							std			 	= txtValue.split("\\|")[12];
	    							dateAndTime		= txtValue.split("\\|")[13];
	    							
	    						} 
	    						catch(Throwable t)
	    						{
	    							Logger.log(" Error while splitting txtValue : " + t, "IFSCJobDaemon.jsp", "IFSCJobDaemon", t, Logger.CRITICAL, groupId);
	    						}
	    						
	    						Logger.log("action :"+action+": productType :"+productType+": ifscCode :"+ifscCode+": bankCode :"+bankCode+":branchCode :"+branchCode+
	    								": bankName :"+bankName+"branchName :"+branchName+": cityName :"+cityName+": address :"+address+": micrCode :"+micrCode
	    								+": district :"+district+": state :"+state+": std :"+std+": dateAndTime :"+dateAndTime, "IFSCJobDaemon.java","IFSCJobDaemon", null, Logger.INFO, groupId);
	    					       
	    						
	    						String bankId = ifscCode.substring(0, 4);
	    						
	    						ArrayList ifscInfo = new ArrayList();
	    						ifscInfo.add(groupId);
	    						ifscInfo.add(bankId);
	    						ifscInfo.add(ifscCode);
	    						ifscInfo.add(bankCode);
	    						ifscInfo.add(branchCode);
	    						ifscInfo.add(bankName);
	    						ifscInfo.add(branchName);
	    						ifscInfo.add(cityName);
	    						ifscInfo.add(address);
	    						ifscInfo.add(micrCode);
	    						ifscInfo.add(district);
	    						ifscInfo.add(state);
	    						ifscInfo.add(std);
	    						ifscInfo.add(dateAndTime);
	    						ifscInfo.add(productType);
	    						
	    						if(bankName.contains("ICICI"))
	    							ifscInfo.add("Y");
	    						else
	    							ifscInfo.add("N");
	    						
	    						if("ADD".equals(action))
	    						{
	    							int addResult = 0, addBranchResult = 0, addGrpBankResult = 0;
	    							
	    							addResult = addBank(ifscInfo);
	    							addBranchResult = addBankBranch(ifscInfo);
	    							addGrpBankResult = addgroupBank(ifscInfo);
	    							
	    							Logger.log("addResult :"+addResult+": addBranchResult :"+addBranchResult+": addGrpBankResult :"+addGrpBankResult, "IFSCJobDaemon.java","IFSCJobDaemon", null, Logger.INFO, groupId);
	    				        } 
	    						else if("MODIFY".equals(action)) 
	    						{
	    							int modifyResult = 0;
	    							modifyResult = updateBankBranch(ifscInfo);
	    							
	    							Logger.log("modifyResult :"+modifyResult, "IFSCJobDaemon.java","IFSCJobDaemon", null, Logger.INFO, groupId);
	    				        } 
	    						else if("DELETE".equals(action)) 
	    				        {
	    							int deleteResult = 0;
	    							deleteResult =  deleteBankBranch(groupId,ifscCode);
	    							
	    							Logger.log("deleteResult :"+deleteResult, "IFSCJobDaemon.java","IFSCJobDaemon", null, Logger.INFO, groupId);
	    				        } 
	    					}
	    				}
	    			}
	    			catch (IOException e)
	    			{
	    				// TODO Auto-generated catch block
	    				Logger.log("Exception while reading file in outer catch" + e, "IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.CRITICAL, groupId);
	    			}
	            }
				}
			}
			catch (Exception e) 
			{
				// TODO Auto-generated catch block
				Logger.log("Exception while reading file" + e, "IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.CRITICAL, groupId);
			}
						
			Logger.log("End Of Deamon  : ", "IFSCJobDaemon.java","IFSCJobDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check IFSCJobDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public ArrayList checkDaemonStatus(String groupId, String daemonName)
	{
		ArrayList daemonResult   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
		
		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public int addBank(ArrayList ifscInfo) 
	{
		//ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{	
			int result = checkifBankExists((String)ifscInfo.get(1),(String)ifscInfo.get(0));
			
			Logger.log(" checkifBankExists result  : " + result,"IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.INFO, (String) ifscInfo.get(0));

			if (result != -9)
			{
				insQry.append("	INSERT INTO Bank( 		 	");
				insQry.append("		bankId,					");
				insQry.append("		bankName,               ");
				insQry.append("		branchName,          	");
				insQry.append("		bankAddress,            ");
				insQry.append("		bankcontactName,        ");	
				insQry.append("		designation,			");
				insQry.append("		telNo	,				");
				insQry.append("		isActive				");
				insQry.append("		) VALUES(				");
				insQry.append("		?,						");	
				insQry.append("		?,	    				");              
				insQry.append("		?,						");			 
				insQry.append("	'"+(String) ifscInfo.get(8)+"',	"); 
				insQry.append("		'',						");
				insQry.append("		'',						");
				insQry.append("		'',						");
				insQry.append("		'Y'						");
				insQry.append("		)						");
	
				params.add((String) ifscInfo.get(1));//bankId
				paramTypes.add(0);
				params.add((String) ifscInfo.get(5));//bankName
				paramTypes.add(0);			
				params.add((String) ifscInfo.get(6));//branchName
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String) ifscInfo.get(0));
					
					Logger.log(" addIFSCCodeBank insQry  : " + insQry + "\n params  : " + params + "\n insertResult  : "+ insertResult,"IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.INFO, (String) ifscInfo.get(0));
					
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addIFSCCodeBank", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, (String) ifscInfo.get(0));
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in addIFSCCodeBank", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, (String) ifscInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}

		return insertResult;
	}
	
	public int addBankBranch(ArrayList ifscInfo) 
	{
		//ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ifscInfo.get(0));
		try
		{	
			int result = checkBankBranchExists((String)ifscInfo.get(2),(String)ifscInfo.get(0));

			Logger.log(" checkBankBranchExists result  : " + result ,"IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.INFO, (String) ifscInfo.get(0));

			if (result != -9)
			{
				insQry.append("	INSERT INTO BankBranch( 	");
				insQry.append("		bankId,					");
				insQry.append("		countryCode,            ");
				insQry.append("		ifscCode,               ");
				insQry.append("		productType,            ");
				insQry.append("		branchCode,             ");
				insQry.append("		bankName,               ");
				insQry.append("		branchName,          	");
				insQry.append("		city,            		");
				insQry.append("		branchAddress,          ");
				insQry.append("		micrCode,            	");
				insQry.append("		district,         	  	");
				insQry.append("		state,        			");	
				insQry.append("		isActive,        		");	
				insQry.append("		sourceType,        		");	
				insQry.append("		createdBy,        		");	
				insQry.append("		createdUlId,        	");	
				insQry.append("		Createdate				");
				insQry.append("		) VALUES(				");
				insQry.append("		?,						");	
				insQry.append("		'IN',	    			");              
				insQry.append("		?,						");			 
				insQry.append("		?,						");  
				insQry.append("		?,						");
				insQry.append("		?,						");
				insQry.append("		?,						");
				insQry.append("		?,						");
				insQry.append("		'"+(String) ifscInfo.get(8)+"',		");
				insQry.append("		?,						");
				insQry.append("		?,						");
				insQry.append("		?,						");
				insQry.append("		'Y',					");
				insQry.append("		'Montran',				");
				insQry.append("		'-7',					");
				insQry.append("		'-33',					");
				insQry.append("		"+currentdatetime+"		");
				insQry.append("		)						");
	
				params.add((String) ifscInfo.get(1));
				paramTypes.add(0);
				params.add((String) ifscInfo.get(2));
				paramTypes.add(0);			
				params.add((String) ifscInfo.get(14));
				paramTypes.add(0);
				params.add((String) ifscInfo.get(4));
				paramTypes.add(0);
				params.add((String) ifscInfo.get(5));
				paramTypes.add(0);
				params.add((String) ifscInfo.get(6));
				paramTypes.add(0);
				params.add((String) ifscInfo.get(7));
				paramTypes.add(0);
				params.add((String) ifscInfo.get(9));
				paramTypes.add(0);
				params.add((String) ifscInfo.get(10));
				paramTypes.add(0);
				params.add((String) ifscInfo.get(11));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String) ifscInfo.get(0));
					
					Logger.log(" addBankBranch insQry  : " + insQry + "\n params  : " + params + "\n insertResult  : "+ insertResult,"IFSCJobDaemon.java", "IFSCJobDaemon", null, Logger.INFO, (String) ifscInfo.get(0));
					
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addBankBranch", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, (String) ifscInfo.get(0));
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}
			
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in addBankBranch", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, (String) ifscInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}

		return insertResult;
	}
	
	public int updateBankBranch(ArrayList ifscInfo)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ifscInfo.get(0));
		
		try
		{	
			updQry.append(" UPDATE BankBranch SET		");
			updQry.append("		productType		= '"+(String) ifscInfo.get(14)+"'	,	");
			updQry.append("		branchCode		= '"+(String) ifscInfo.get(4)+"'	,	");
			updQry.append("		bankName		= '"+(String) ifscInfo.get(5)+"'	,	");
			updQry.append("		branchName		= '"+(String) ifscInfo.get(6)+"'	,	");
			updQry.append("		city			= '"+(String) ifscInfo.get(7)+"'	,	");
			updQry.append("		branchAddress	= '"+(String) ifscInfo.get(8)+"'	,	");
			updQry.append("		micrCode		= '"+(String) ifscInfo.get(9)+"'	,	");
			updQry.append("		district		= '"+(String) ifscInfo.get(10)+"'	,	");
			updQry.append("		state			= '"+(String) ifscInfo.get(11)+"'	,	");
			updQry.append("		UpdatedDate		= "+currentdatetime+"	,				");
			updQry.append("		updatedBy		= '-7',									");
			updQry.append("		updatedUlId		= '33',									");
			updQry.append("		sourceType		= 'Montran'								");
			updQry.append("	WHERE 		ifscCode		= ?								");

			params.add((String) ifscInfo.get(2));
			paramTypes.add(0);	
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String) ifscInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateBankBranch", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, (String) ifscInfo.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}		
		return updateResult;
	}
	
	public int deleteBankBranch(String groupId, String ifscCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer delQry				= new StringBuffer();
		int deleteResult				= -1;
		
		try
		{	
			delQry.append(" DELETE				"); 
			delQry.append(" FROM				");
			delQry.append("  	BankBranch		");
			delQry.append(" WHERE				");
			delQry.append("		ifscCode   = ?	"); 
			
			params.add(ifscCode);
			paramTypes.add(0);
			
			try 
			{
				deleteResult = repository.executeQuery(delQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deleteBankBranch", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, groupId);
				deleteResult = -1;
			}
			finally
			{
				delQry 		= null;
				params 		= null;
				paramTypes 	= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in deleteBankBranch main catch", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, groupId);
			deleteResult = -1;
		}
		finally
		{
			delQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return deleteResult;
	}
	
	public int checkifBankExists(String bankId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = 1;
		
		StringBuffer selectRecordQry = new StringBuffer("SELECT bankId FROM Bank WHERE bankId = ?");

		params.add(bankId);
		paramTypes.add(0);

		ArrayList recordData  = new ArrayList();
		try
		{
			//Logger.log("checkCountryExists : "+selectRecordQry.toString(), "Country.java", "Country", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkifBankExists", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL,groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return result;
	}
	
	public int checkBankBranchExists(String ifscCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT ifscCode FROM BankBranch WHERE ifscCode = ?");

		params.add(ifscCode);
		paramTypes.add(0);

		ArrayList recordData  = new ArrayList();
		try
		{
			//Logger.log("checkCountryExists : "+selectRecordQry.toString(), "Country.java", "Country", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkBankBranchExists", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL,groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return result;
	}
	
	public int addgroupBank(ArrayList groupBankData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)groupBankData.get(1));
		
		try
		{
			int result = checkGroupCountryCurrencyExists((String)groupBankData.get(0),(String)groupBankData.get(1));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupBanks  (					");
				insQry.append("		groupId,								");//1 groupId
				insQry.append("		countryCode,							");//2 countryCode
				insQry.append("		currencyCode,							");//3 currencyCode
				insQry.append("		bankId,									");//4 bankId 
				insQry.append("		bankCode,								");//5 bankCode
				insQry.append("		bankType,								");//6 bankType
				insQry.append("		isSponserBank,							");//7isSponserBank
				insQry.append("		receiveModeCode,						");//8 receiveModeCode
				insQry.append("		isSameBank,								");//9 isSameBank
				insQry.append("		isIMPSReady,							");//9 isIMPSReady
				insQry.append("		bankAddress,							");//14 bankAddress
				insQry.append("		isActive,								");//22 isACtive
				insQry.append("		bankContactName,						");//22 bankContactName
				insQry.append("		designation,							");//22 designation
				insQry.append("		telNo,									");//22 telNo
				insQry.append("		ISSETTLEMENTACCOUNT,					");//22 ISSETTLEMENTACCOUNT
				insQry.append("		LOWBALANCENOTIFICATIONAPPL,				");//22 LOWBALANCENOTIFICATIONAPPL
				insQry.append("		createdBy,								");//23createdBy        
				insQry.append("		createdDate)							");//24 createdDate
				insQry.append("	VALUES ( ?, 'IN', 'INR' , ?, ?, 'D', 'N', 'DC', ?, 'N',?,'Y',?,'Branch Manager','1234567890','N','N', '-7', " + currentdatetime + " )");
				 
				params.add((String)groupBankData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)groupBankData.get(1));//bankId
				paramTypes.add(0);
				params.add((String)groupBankData.get(1));//bankId
				paramTypes.add(0);
				params.add((String)groupBankData.get(15));//isSameBank
				paramTypes.add(0);
				params.add((String)groupBankData.get(8));//bankAddress
				paramTypes.add(0);
				params.add((String)groupBankData.get(5));//bankName
				paramTypes.add(0);
			
				try 
				{				
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)groupBankData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addgroupBank",  "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, (String)groupBankData.get(0));
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addgroupBank", "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, (String)groupBankData.get(0));
			insertResult = -1;
		}

		finally
		{
			insQry       = null;
			params       = null;
			paramTypes   = null;			
		}	

		return insertResult;
	} 
	
	public int checkGroupCountryCurrencyExists(String groupId, String bankId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM GroupBanks WHERE upper(groupId) = upper( ? ) and upper(countryCode) = upper( 'IN' ) and upper(currencyCode) = upper( 'INR' ) and upper(bankId) = upper( ? ) ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(bankId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupBanksExists",  "IFSCJobDaemon.java", "IFSCJobDaemon", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}
}
