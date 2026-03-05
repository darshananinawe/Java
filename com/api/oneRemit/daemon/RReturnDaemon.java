package com.api.oneRemit.daemon;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class RReturnDaemon {
	
	private com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();

	public void process ()
	{
		ArrayList transactionValues =new ArrayList();
		ArrayList transactionDetails  = new ArrayList();
		ArrayList<String[]> reportData = new ArrayList<>();
		
		String groupId  = "IUK";		
		String fromDate = "";
		String toDate   = "";
	
		Calendar today = Calendar.getInstance();
		
		
		Calendar firstCycle = Calendar.getInstance();
		firstCycle.set(Calendar.DATE, 4); //set date to 4 of the month
		Calendar calc = Calendar.getInstance();
		SimpleDateFormat ff = new SimpleDateFormat("dd-MM-yyyy");

		if(today.after(firstCycle)) {
			//cycle: 04 th of the month to 19 th of the month
			
			calc.set(Calendar.DATE, 4);
			fromDate = ff.format(calc.getTime());
			calc.set(Calendar.DATE, 19);
			toDate = ff.format(calc.getTime());
			
		}else {
			//cycle: 20 th of the month to 03 rd of the month
			
			calc.set(Calendar.DATE, 20);
			fromDate = ff.format(calc.getTime());
			calc.set(Calendar.DATE, 3);
			toDate = ff.format(calc.getTime());
			
		}
		
		
		transactionValues.add(groupId);
		transactionValues.add(fromDate);
		transactionValues.add(toDate);
		
		try
		{
			transactionDetails = getRReturnReportDetails(transactionValues);//txnQryCntrl
		}
		catch (Throwable t)
		{
			Logger.log("Error in getRReturnReportDetails()", "RReturnDaemon.java","RReturnDaemon", t, Logger.CRITICAL);
		}
		
		
		if(transactionDetails != null && transactionDetails.size() > 0)
		{
			for(int x = 0; x < transactionDetails.size(); x++)
			{
				String [] temp	= (String [])transactionDetails.get(x);
				String [] temp2 = new String[21];
				String [] temp1 = new String[21];
				
				String purposeId = temp[6] == null ? "" : temp[6];
				
				ArrayList purposeData = new ArrayList();
				String rbiPurposeCode = "",rbiPurposeDesc = "", amtArrivedDate = "" ;

				try
				{
					purposeData = getRBIPurpose(purposeId, groupId);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getRBIPurpose for purposeId : " + purposeId, "RReturnDaemon.java", "rReturnReport", t, Logger.CRITICAL);
					purposeData = null;
				}
				
				if(purposeData != null && purposeData.size() > 0)
				{
					String [] tempPur	= (String [])purposeData.get(0);
					
					rbiPurposeCode = tempPur[1] == null ? "" : tempPur[1];
					rbiPurposeDesc = tempPur[2] == null ? "" : tempPur[2];
				}
				
				if(x == 0)
				{
					temp2[0] ="country_cd";
					temp2[1] ="acc_no";
					temp2[2] ="bank_name";  
					temp2[3] ="tran_id";  
					temp2[4] ="tran_date";  
					temp2[5] ="amount";  
					temp2[6] ="tran_type";  
					temp2[7] ="narration";  
					temp2[8] ="inst_no";  
					temp2[9] ="inst_date";  
					temp2[10] ="remarks";  
					temp2[11] ="ref_no";
					temp2[12] ="balance"; 
					temp2[13] ="modified_deleted";
					temp2[14] ="created";
					temp2[15] ="entered";
					temp2[16] ="posted";
					temp2[17] ="verified";
					temp2[18] ="purpose_code";
					temp2[19] ="remit_cntry";
					temp2[20] ="service_country_code";
					
					reportData.add(temp2);
				}
				
				temp1[0]=	temp[0] == null ? "" : temp[0];
				temp1[1]=	temp[1] == null ? "" : temp[1];
				
				if("IUK".equals(groupId))
					temp1[2] = "ICICI BANK UK LIMITED";
				else
					temp1[2] = "ICICI BANK CANADA";
				
				temp1[3]=	"";
				temp1[4]=	temp[2] == null ? "" : temp[2].split(" ")[0];					
				temp1[5]=	temp[3] == null ? "" : temp[3];
				temp1[6]=	"";
				temp1[7]=	"";
				temp1[8]=	"";
				temp1[9]=	temp[2] == null ? "" : temp[2].split(" ")[0];					
				temp1[10]=	rbiPurposeCode;
				temp1[11]=	"";
				temp1[12]=	"";
				temp1[13]=	"";
				temp1[14]=	"";
				temp1[15]=	"";
				temp1[16]=	"";
				temp1[17]=	"";
				temp1[18]=	rbiPurposeCode;
				temp1[19]=	"";
				temp1[20]=	temp[5] == null ? "" : temp[5];
				
				reportData.add(temp1);
			}
			
			String fileData ="";
			
			try {
				fileData = writeToFile(reportData);
			} catch (Throwable e1) {
				Logger.log(e1.getMessage(), "RReturnDaemon.java", "RReturnDaemon", e1, Logger.CRITICAL);
			}
			//System.out.println("fileData :"+fileData);
			

			
			try {
				
				String path = EnvProperties.getValue("FINTELIXPATH");
				SimpleDateFormat format = new SimpleDateFormat("ddMMyyhhmmss");
				
				FileOutputStream fw = new FileOutputStream(new File(path + "rReturnReport_"+format.format(new Date()) +".csv"));
				FileOutputStream fwbkp = new FileOutputStream(new File(path + "backup/rReturnReport_"+format.format(new Date()) + ".csv"));

				fw.write(fileData.getBytes());
				fw.flush();
				fw.close();
				fwbkp.write(fileData.getBytes());
				fwbkp.flush();
				fwbkp.close();
				
			} catch (IOException e) {
				Logger.log(e.getMessage(), "RReturnDaemon.java", "RReturnDaemon", e, Logger.CRITICAL);
			}
		}

	}
	

	public String writeToFile(ArrayList data)throws Throwable
	{
		String fileData = "";
		
		for(int i = 0; i < data.size(); i++)
		{
			
			String [] recordData = (String[])data.get(i);
			
			for(int j = 0;j < recordData.length ;j++ )
			{
				fileData += recordData[j];

				if(j != recordData.length - 1)
				{	
					fileData += "|";
				}
				else
				{
					if(i != data.size() - 1)
					{	
						fileData += "\r\n";
					}
				}
			}
		}

		return fileData.trim();
	}

	public ArrayList getRReturnReportDetails(ArrayList transactionValues)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append("	SELECT 												");
			selectQry.append("	  	a.sendCountryCode,								");//0
			selectQry.append("		CASE											");	
			selectQry.append("			WHEN b.mandateType ='IFT' THEN g.accountNo	");	
			selectQry.append("			WHEN b.mandateType ='IMPS' THEN g.accountNo	");	
			selectQry.append("			WHEN b.mandateType='NEFT' THEN g.accountNo	");
			selectQry.append("			WHEN b.mandateType ='RTGS' THEN g.accountNo	");	
			selectQry.append("			WHEN b.mandateType='UPI' THEN g.accountNo	");
			selectQry.append("			ELSE ''										");	
			selectQry.append("		END accountNo,									");//1
			selectQry.append("		a.bookingDate,									");//2
			selectQry.append("		a.recvAmount,									");//3
			selectQry.append("		b.updatedDate,									");//4
			selectQry.append("		cc.countryCode,									");//5
			selectQry.append("		a.fircPurpose									");//6
			selectQry.append("	FROM												");
			selectQry.append("		Transactions a									");
			selectQry.append("		LEFT JOIN TxnCipDtls f LEFT JOIN (select sendAccId,sortcode from senderaccount) o ON  f.sendAccId = o.sendAccId ON a.rgtn = f.rgtn 							  ");
			selectQry.append("		LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn 					  ");
			selectQry.append("		LEFT JOIN TxnAmtCollectionStatusDetails d ON a.rgtn = d.rgtn, ");
			selectQry.append("		TransactionStatusDetails b,									  ");
			selectQry.append("		GroupCountryMandate g, 										  ");	
			selectQry.append("		Sender C LEFT JOIN Country	cc ON cc.countryCode = c.countryCode ");
			selectQry.append("	WHERE a.sendUserId 	=	c.userId 					");
			selectQry.append("	AND a.sendGroupId 	= 	c.groupId 					");	 
			selectQry.append("	AND a.rgtn 			= 	b.rgtn 						");
			selectQry.append("	AND a.sendGroupId 	=	g.groupId 					");	
			selectQry.append("	AND b.mandateType 	= 	g.mandateCode 				");
			selectQry.append("	AND a.sendGroupId 	= 	? 							");
			selectQry.append("	AND a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime,? + ' 23:59',104) ");
			selectQry.append("  ORDER BY a.bookingdate DESC	"); 

			params.add((String)transactionValues.get(0));
			paramTypes.add(0);
			params.add((String)transactionValues.get(1)); 
			paramTypes.add(0);
			params.add((String)transactionValues.get(2)); 
			paramTypes.add(0);	

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)transactionValues.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getRReturnReportDetails ", "RReturnDaemon.java", "rReturnReport", t, Logger.CRITICAL);				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRReturnReportDetails ", "RReturnDaemon.java", "rReturnReport", t, Logger.CRITICAL);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getRBIPurpose(String purposeId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT 						");		             
		query.append("		a.rbiPurId,				"); //0              
		query.append("		a.rbiPurposeCode,		"); //1             
		query.append("		b.rbiPurposeDesc		"); //2            
		query.append("	FROM						"); 			
		query.append("		GroupUserPurposeMap a LEFT JOIN rbiPurposeMaster b on  b.rbiPurId = a.rbiPurId	");
		query.append("	WHERE						"); 
		query.append("		purposeId	= ?			"); 
		query.append("	order by b.createdDate desc ");

		params.add(purposeId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRBIPurpose", "RReturnDaemon.java", "rReturnReport", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
}
