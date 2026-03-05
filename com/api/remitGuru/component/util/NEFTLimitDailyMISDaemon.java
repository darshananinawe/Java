package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;

public class NEFTLimitDailyMISDaemon {
	
	private com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();

	public void callDaemon(String groupId)
	{
		ArrayList txnData  = new ArrayList();
		ArrayList<String[]> reportData = new ArrayList<>();
		
		try
		{
			txnData = getNEFTLimit(groupId);
		}
		catch (Throwable t)
		{
			Logger.log(	"Error in getNEFTReportDetails()", "NEFTLimitDailyMISDaemon.java","NEFTLimitDailyMISDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("txnData.size() :" +txnData.size(), "NEFTLimitDailyMISDaemon.java","NEFTLimitDailyMISDaemon", null, Logger.INFO,groupId);
		
		if(txnData != null && txnData.size() > 0)
		{
			for(int x = 0; x < txnData.size(); x++)
			{
				String [] temp	= (String [])txnData.get(0);
				String [] temp2 = new String[7];
				String [] temp1 = new String[7];
				
				String partnerName ="ICICI Bank Canada";
				
				if("IUK".equals(groupId))
					partnerName ="ICICI Bank UK";
				
				if(x == 0)
				{
					temp2[0] ="Sr.No "; 
					temp2[1] ="Vostro account number";  
					temp2[2] ="Name of the Partner";  
					temp2[3] ="Limit defined(INR) (NON OPS Hours)";  
					temp2[4] ="Limit used(INR) (NON OPS Hours)";  
					temp2[5] ="Limit defined(INR) (Weekend/Holiday)"; 
					temp2[6] ="Limit used(INR) (Weekend/Holiday)"; 

					reportData.add(temp2);
				}

				temp1[0] = ""+(x+1);
				temp1[1]=	temp[0] == null ? "" : temp[0];
				temp1[2]=	partnerName;
				temp1[3]=	temp[1] == null ? "" : temp[1];
				temp1[4]=	temp[2] == null ? "" : temp[2];
				temp1[5]=	temp[3] == null ? "" : temp[3];
				temp1[6]=	temp[4] == null ? "" : temp[4];
				
				reportData.add(temp1);
			}
		
			HSSFWorkbook hwb1 = new HSSFWorkbook();
			String outputNameWithPath = "";
			
			try 
			{
				hwb1 = writeToFileExcel(reportData);
			} 
			catch (Throwable e1)
			{
				Logger.log(e1.getMessage(), "NEFTLimitDailyMISDaemon.java", "NEFTLimitDailyMISDaemon", e1, Logger.CRITICAL,groupId);
			}
			
			try 
			{
				String path = EnvProperties.getValue("KYCDOCPATH") + "NEFTDownload/";
				SimpleDateFormat format = new SimpleDateFormat("ddMMyyyy");
				outputNameWithPath = path + "NEFTLimitReport"+format.format(new Date()) +".xls";
				
				Logger.log("outputNameWithPath :" +outputNameWithPath, "NEFTLimitDailyMISDaemon.java","NEFTLimitDailyMISDaemon", null, Logger.INFO,groupId);
				
				FileOutputStream out1 = new FileOutputStream(new File(outputNameWithPath));
				hwb1.write(out1);
				out1.close();
			} 
			catch (IOException e)
			{
				Logger.log(e.getMessage(), "NEFTLimitDailyMISDaemon.java", "NEFTLimitDailyMISDaemon", e, Logger.CRITICAL,groupId);
			}
			
			try
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId(groupId);	
				eh.setEventName("NEFT_LIMIT_MIS_MAIL");
				eh.setAttachmentFilePath(outputNameWithPath);
				int mailSent = eh.raiseEvent();
				
				Logger.log("mailSent :" +mailSent, "NEFTLimitDailyMISDaemon.java","NEFTLimitDailyMISDaemon", null, Logger.INFO,groupId);
			}
			catch (Throwable e)
			{
				Logger.log(e.getMessage(), "NEFTLimitDailyMISDaemon.java", "NEFTLimitDailyMISDaemon", e, Logger.CRITICAL,groupId);
			}
		}
	}

	public ArrayList getNEFTLimit(String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		try
		{	
			selectQry.append("SELECT 								");
			selectQry.append(" 	a.accountNo,						");//0
			selectQry.append(" 	t.nonopsHrslimDefined,            	");//1
			selectQry.append(" 	t.nonopsHrslimUsed,					");//2
			selectQry.append(" 	t.WE_HDHrslimDefined,				");//3
			selectQry.append(" 	t.WE_HDHrslimUsed					");//4
			selectQry.append(" FROM GroupCountryMandate a,          ");
			selectQry.append(" 		TxnDisbLimitMaster t   			");
			selectQry.append(" WHERE                          		");
			selectQry.append(" 	   a.groupId = ?         			");
			selectQry.append(" AND a.groupId = t.groupId			");     
			selectQry.append(" AND a.countrycode = 'IN'				");     
			selectQry.append(" AND a.mandateCode = 'IFT'            ");     
			selectQry.append(" order by t.updatedDate desc          ");     
			
			params.add(groupId);
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				
				Logger.log("result :"+result.size()+": \n selectQry :"+selectQry+": \n params :"+params, "NEFTLimitDailyMISDaemon.java", "NEFTLimitDailyMISDaemon", null, Logger.INFO,groupId);	
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getNEFTReportDetails ", "NEFTLimitDailyMISDaemon.java", "NEFTLimitDailyMISDaemon", t, Logger.CRITICAL,groupId);				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNEFTReportDetails ", "NEFTLimitDailyMISDaemon.java", "NEFTLimitDailyMISDaemon", t, Logger.CRITICAL,groupId);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}

		return result;
	}
	
	public HSSFWorkbook writeToFileExcel(ArrayList data)
	{	
		HSSFWorkbook hwb = new HSSFWorkbook();

		try
		{	
			HSSFSheet sheet =  hwb.createSheet("LimitReport");
			//set 1st row 1st column selected
			sheet.showInPane((short)0, (short)0);
			int d=0, columnCount=0;
			if(data != null && data.size() > 1)
			{
				for(int x =0; x < data.size(); x++)
				{
					String[] temp = (String[])data.get(x);
					
					HSSFRow rowhead3 = sheet.createRow(d++);

					columnCount = temp.length;
					
					for (int i=0; i<columnCount; i++)
					{
						Cell cell03 = rowhead3.createCell(i);
						
						if(d==1)
						{
							HSSFCellStyle cellStyle = hwb.createCellStyle();
							HSSFFont font = hwb.createFont();
							font.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
							cellStyle.setFont(font);
							cell03.setCellStyle(cellStyle);
							cell03.setCellStyle(cellStyle);
						}
						
						cell03.setCellValue(temp[i]);
					}
				}
				for(short col=0; col<columnCount; col++)	//for auto size columns
					sheet.autoSizeColumn(col);			
				sheet.setSelected(true);
			}
		}
		catch ( Exception ex )
		{ 
			Logger.log("Error in creating FileExcel :: ", "NEFTLimitDailyMISDaemon.java", "NEFTLimitDailyMISDaemon.java", ex, Logger.CRITICAL);
		} 
		return hwb;
	}
}
