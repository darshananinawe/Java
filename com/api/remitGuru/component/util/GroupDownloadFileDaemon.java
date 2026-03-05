package com.api.remitGuru.component.util;
import java.util.ArrayList;
import java.util.zip.ZipEntry;
import java.io.ByteArrayOutputStream;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.*;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;

import com.api.remitGuru.component.util.Logger;



public class GroupDownloadFileDaemon {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	
	 public void exportViewDownload(String groupId) {
	        String fileName = "";
	        String fileDownloadType = "" , downloadedFileName = "" , downloadedFilePath = "" , downloadFor = "", createdDate;

	        String selectedCountryCode = "";
	        String selectedBankId = "";
	        String processingStatus = "";
	        String downloadPath = EnvProperties.getPropertyValue("FILE_DOWNLOAD_PATH") ==  null ?  "" : EnvProperties.getPropertyValue("FILE_DOWNLOAD_PATH") ;
	        ArrayList reportData = new ArrayList();
	        
	        ArrayList reportDataRequest =  getGroupFileDownloadDaemonRequestDtls(groupId);
	        
	        
	        for(int i = 0; i < reportDataRequest.size(); i++)
			{
	        if(null != reportDataRequest && reportDataRequest.size() >0)
			{
				String[] tmpCrt = (String[])reportDataRequest.get(i);
				selectedBankId      = tmpCrt[0] == null ? "" : tmpCrt[0];
			    processingStatus    = tmpCrt[1] == null ? "" : tmpCrt[1];
			    selectedCountryCode = tmpCrt[2] == null ? "" : tmpCrt[2];
			    downloadFor         = tmpCrt[4] == null ? "" : tmpCrt[4];
			    groupId             = tmpCrt[5] == null ? "" : tmpCrt[5];
			    fileDownloadType    = tmpCrt[6] == null ? "" : tmpCrt[6];
			    downloadedFileName  = tmpCrt[7] == null ? "" : tmpCrt[7];
			    downloadedFilePath  = tmpCrt[8] == null ? "" : tmpCrt[8];
			    createdDate  		= tmpCrt[9] == null ? "" : tmpCrt[9];
			    
			 // Extract yyyy-mm-dd
			    String createdDateOnly = "";
			    if (createdDate != null && createdDate.contains(" ")) {
			        createdDateOnly = createdDate.split(" ")[0];
			    } else {
			        createdDateOnly = createdDate; 
			    }

			    fileName = selectedBankId + "_" + downloadFor + "_" + createdDateOnly;

			    Logger.log("Generated fileName : " + fileName,
			            "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO, groupId);
			}
	        
	        Logger.log(
	        	    "selectedBankId : " + selectedBankId +
	        	    "\n selectedCountryCode : " + selectedCountryCode +
	        	    "\n processingStatus :" + processingStatus +
	        	    "\n fileDownloadType :" + fileDownloadType +
	        	    "\n downloadedFileName :" + downloadedFileName +
	        	    "\n downloadedFilePath :" + downloadedFilePath,
	        	    "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO, groupId
	        	);

	        if ("P".equals(processingStatus) && "BANK_BRANCH".equals(downloadFor)) {
	             reportData = exportViewDownloadData(groupId,fileDownloadType,selectedCountryCode,selectedBankId);
	        }
	        else
	        {
	        	Logger.log("Inside Else of Export View Download", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO);
	        }
	        
	        if ("P".equals(processingStatus) && "BANK_BRANCH".equals(downloadFor)) {
	            //  Setting status = W before starting CSV creation
	            int wipUpdate = updategrpDisbFileDownloadAsWIP(groupId, selectedBankId, downloadFor, selectedCountryCode);
	            
	            if (wipUpdate > 0) {
	            	Logger.log("Inside IF STATUS of Export View Download", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO);
	                reportData = exportViewDownloadData(groupId,fileDownloadType,selectedCountryCode,selectedBankId);
	            } else {
	            	Logger.log("Inside Else of Export View Download", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO);
	                continue;  
	            }
	        }

	        Logger.log("123 exportViewDownloadData Query : " + reportData.size() + "\nfileName : " + fileName,
	                "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO);

	        // Excel Logic
	        if ("Excel".equalsIgnoreCase(fileDownloadType)) {
	            HSSFWorkbook hwb1 = downloadFileExcel(reportData, fileName);
	            try (java.io.FileOutputStream op = new java.io.FileOutputStream(fileName + ".xls")) {
	                hwb1.write(op);
	                op.flush();
	                Logger.log("Excel file generated successfully: " + fileName + ".xls",
	                        "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO);
	            } catch (Exception e) {
	                Logger.log("Error writing Excel file", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", e, Logger.CRITICAL);
	            }
	        }

	        // Zip Excel Logic
	        if ("ZipExcel".equalsIgnoreCase(fileDownloadType)) {
	            try {
	                HSSFWorkbook hwb1 = downloadFileExcel(reportData, fileName);
	                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
	                hwb1.write(byteArrayOutputStream);
	                byte[] excelBytes = byteArrayOutputStream.toByteArray();

	                File zipFile = new File(fileName + ".zip");
	                try (java.util.zip.ZipOutputStream zipOut = new java.util.zip.ZipOutputStream(new java.io.FileOutputStream(zipFile))) {
	                    ZipEntry zipEntry = new ZipEntry(fileName + ".xlsx");
	                    zipOut.putNextEntry(zipEntry);
	                    zipOut.write(excelBytes);
	                    zipOut.closeEntry();
	                }
	                byteArrayOutputStream.close();

	                Logger.log("Zip file generated successfully: " + fileName + ".zip",
	                        "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO, groupId);

	            } catch (Exception e) {
	                Logger.log("Error converting Excel to Zip", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", e, Logger.CRITICAL, groupId);
	            }
	        }
	        // CSV Logic
	        if ("Csv".equalsIgnoreCase(fileDownloadType)) {
	            if (!reportData.isEmpty()) {
	            	File csvFile = new File(downloadPath + File.separator + fileName + ".csv");

	            	boolean csvGenerated = false;
	            	String finalFileName = fileName + ".csv";  // new generated name
	            	String finalPath = downloadPath + finalFileName;
	            	try (PrintWriter writer = new PrintWriter(new FileWriter(csvFile))) {
	                    for (int j = 0; j < reportData.size(); j++) {
	                        writer.print(reportData.get(j));
	                        if (j != reportData.size() - 1) {
	                            writer.print("\r\n");
	                        }
	                    }
	                    Logger.log("CSV file generated successfully: " + fileName + ".csv" +"\n csvFile Path :"+csvFile + "\n finalPath :"+finalPath + "\n finalFileName :"+finalFileName,
	                            "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO, groupId);
	                    csvGenerated = true;
	                } catch (Exception e) {
	                    Logger.log("Error writing CSV file", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", e, Logger.CRITICAL, groupId);
	                    csvGenerated = false;
	                }
		                if (csvGenerated) {
		                    int updateResult = updateGroupDisbFileDownloadStatus(groupId, finalPath, finalFileName);
		                    Logger.log("Update status result: " + updateResult,
		                            "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO, groupId);
		                }
		            } else {
		                Logger.log("CSV generation skipped: reportData is empty",
		                        "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.WARNING, groupId);
		            }
	            }
	        }
	    }
	 
	 
	 public int updateGroupDisbFileDownloadStatus(String groupId, String filePath, String downloadedFileName)
		{     
			int insertResult				= -1;
			StringBuffer insQry				= new StringBuffer();
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			
			try
			{
				insQry.append(" UPDATE GroupFileDownloadDtls SET ");
				insQry.append("     processingStatus = 'C', ");
				insQry.append("     downloadedFilePath = ?, ");
				insQry.append("     downloadedFileName = ? ");
				insQry.append(" WHERE 						");
				insQry.append("     groupId = ? ");
				insQry.append("     AND processingStatus = 'W' ");
				insQry.append("     AND isActive = 'Y' ");

				
				params.add(filePath); //filePath
				paramTypes.add(0);	
				params.add(downloadedFileName); //downloadedFileName
				paramTypes.add(0);
				params.add(groupId); //GroupId
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, groupId);
					Logger.log("updateGroupDisbFileDownloadStatus : "+insertResult + "\n params :"+params, "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateGroupDisbFileDownloadStatus", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", t, Logger.CRITICAL, groupId);
					insertResult = -1;
				}			
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateGroupDisbFileDownloadStatus", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}
			finally
			{
				params     = null;
				paramTypes = null;
				insQry     = null;
			}

			return insertResult;
		} 
	 
	 public int updategrpDisbFileDownloadAsWIP(String groupId, String bankId, String downloadFor, String originCountryCode) {
		    int result = -1;
		    StringBuffer updqry = new StringBuffer();
		    ArrayList<Object> params = new ArrayList<Object>();
		    ArrayList<Integer> paramTypes = new ArrayList<Integer>();

		    try {
		    	updqry.append("UPDATE GroupFileDownloadDtls SET ");
		    	updqry.append(" processingStatus = 'W' ");
		    	updqry.append("WHERE groupId = ? ");
		    	updqry.append(" AND bankId = ? ");
		    	updqry.append(" AND downloadFor = ? ");
		    	updqry.append(" AND sendCountryCode = ? ");
		    	updqry.append(" AND processingStatus = 'P' ");
		        updqry.append(" AND isActive = 'Y' ");

		        params.add(groupId);
		        paramTypes.add(0);
		        params.add(bankId);
		        paramTypes.add(0);
		        params.add(downloadFor);
		        paramTypes.add(0);
		        params.add(originCountryCode);
		        paramTypes.add(0);

		        result = repository.executeQuery(updqry, params, paramTypes, groupId);
		        Logger.log("updategrpDisbFileDownloadAsWIP :"+updqry +"\n params "+params+"\n result::"+result, "GroupDownloadFileDaemon.jsp", "GroupDownloadFileDaemon", null, Logger.INFO, groupId);
		    } catch (Throwable t) {
		        result = -1;
		        Logger.log("Error in updategrpDisbFileDownloadAsWIP", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", t, Logger.CRITICAL, groupId);
		    }

		    return result;
		}

	  
	 public ArrayList getGroupFileDownloadDaemonRequestDtls(String groupId)
	 {
	 	ArrayList<Object> params		= new ArrayList<Object>();
	 	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	 	ArrayList result 				= new ArrayList();
	 	StringBuffer query 				= new StringBuffer();

	 	query.append(" SELECT                   "); 
	 	query.append("	    bankId	,			");  //0
	 	query.append("	    processingStatus,	");  //1
	 	query.append("	    sendCountryCode	,	");  //2
	 	query.append("	    bankId	,			");  //3
	 	query.append("	    downloadFor,		");  //4
	 	query.append("	    groupId	,			");  //5
	 	query.append(" 	downloadedFileType , 	");  //6
	 	query.append(" 	downloadedFileName ,	");  //7
	 	query.append("	downloadedFilePath , 	");  //8
	 	query.append("	createdDate  			");  //9

	 	
	 	query.append(" FROM						");
	 	query.append(" GroupFileDownloadDtls a	");
	 	query.append(" WHERE					");
	 	query.append(" processingStatus = 'P' "); 
	 	query.append(" AND isActive = 'Y'		");
	 	
	/* 	query.append(" AND    a.bankId = ?	    ");
	 	query.append(" AND downloadFor = ?		");
	 	query.append("	originCountryCode = ?   "); */
	 	
	 /*	params.add(originCountryCode);
	 	paramTypes.add(0);
	 	
	 	params.add(bankId);
	 	paramTypes.add(0);
	 	
	 	params.add(downloadFor);
	 	paramTypes.add(0); */

	 	try
	 	{
	 		result = repository.getRepositoryItems(query, params, paramTypes, groupId);
	 		
	 		Logger.log("getGroupFileDownloadDaemonRequestDtls"+query +"\n params "+params+"\n result::"+result, "GroupDownloadFileDaemon.jsp", "GroupDownloadFileDaemon", null, Logger.INFO, groupId);
	 	}
	 	catch(Throwable t)
	 	{
	 		Logger.log("Error in getGroupFileDownloadDaemonRequestDtls", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", t, Logger.CRITICAL,groupId);
	 	}
	 	finally
	 	{
	 		query       = null;
	 		params      = null;
	 		paramTypes  = null;
	 	}

	 	return result;
	 }
	 
	 public ArrayList exportViewDownloadData(String groupId, String downloadType, String selectedCountryCode, String selectedBankId){
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer query 				= new StringBuffer();
			ArrayList result 				= new ArrayList();
			ArrayList reportDataExcel		= new ArrayList();
			ArrayList reportDataCsv			= new ArrayList();
			
			query.append(" SELECT																														");
			query.append("        a.bankid                                      AS 'Bank_Id',													");
			query.append("        b.bankName,																			");
			query.append("        a.countrycode                                 AS 'Country_Code',							");
			query.append("        a.state                                       AS 'State',										");
			query.append("        a.statecode                                   AS 'State_Code',								");
			query.append("        a.city                                        AS 'City',										");
			query.append("        a.citycode                                    AS 'City_Code',								");
			query.append("        a.district                                    AS 'District',									");
			query.append("        a.ifsccode                                    AS 'IFSC_Code',								");
			query.append("        a.micrcode                                    AS 'MICR_Code',								");
			query.append("        a.branchname                                  AS 'Branch_Name',								");
			query.append("        a.branchaddress                               AS 'Branch_Address',							");
			query.append("        a.contact                                     AS 'Contact',									");
			query.append("        a.branchidentifiercode                        AS 'branchIdentifierCode',					");
			query.append("        a.branchidentifiername                        AS 'branchIdentifierName',					");
			query.append("        a.branchidentifervalue                        AS 'branchidentifervalue',					");
			query.append("        a.branchidentifercode1                        AS 'branchIdentifierCode1',					");
			query.append("        a.branchidentifername1                        AS 'branchIdentifierName1',					");
			query.append("        a.branchidentifervalue1                       AS 'branchidentifervalue1',					");
			query.append("        a.branchidentifercode2                        AS 'branchIdentifierCode2',					");
			query.append("        a.branchidentifername2                        AS 'branchIdentifierName2',					");
			query.append("        a.branchidentifervalue2                       AS 'branchidentifervalue2',					");
			query.append("        a.isactive                                    AS 'IS_Active',								");
			query.append("        (SELECT loginid FROM usermaster WHERE a.createdby = userid AND groupid = 'ALN') AS 'Created By',	");
			query.append("        FORMAT(a.createddate, 'dd-MM-yyyy HH:mm:sss') AS 'Created Date',							");
			query.append("        (SELECT loginid FROM usermaster WHERE a.updatedby = userid AND groupid = 'ALN') AS 'Updated By',	");
			query.append("        FORMAT(a.updateddate, 'dd-MM-yyyy HH:mm:sss') AS 'Updated Date'							");
			query.append(" FROM   bankbranch a, bank b																");
			query.append(" WHERE  a.bankId = b.bankId																");
			query.append(" AND    a.bankId = ?																	");
			query.append(" AND    a.countryCode = ?																");
			query.append(" ORDER  BY a.createddate DESC																");


			params.add(selectedBankId);
			paramTypes.add(0);
			params.add(selectedCountryCode);
			paramTypes.add(0);
			
			try
			{
				Logger.log("123 exportViewDownloadData Query : "+ query + "\nparams : " + params, "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO);
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
				Logger.log("exportViewDownloadData Query : "+ query + "\nparams : " + params + "\nresult : " + result.size(), "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.INFO);
				
				if(result != null && result.size() > 0){
					
					String [] temp	= null;
					
					if("Excel".equalsIgnoreCase(downloadType) || "ZipExcel".equalsIgnoreCase(downloadType)  ) {
						//Excel Logic
						for(int i = 0; i < result.size(); i++)
						{
							temp = (String[])result.get(i);
						
							String [] temp2 = new String[28];
							String [] temp1 = new String[28];
						
							if(i == 0)
							{
								temp2[0] = "Bank_Id";
								temp2[1] = "Bank Name";
								temp2[2] = "Country_Code";
								temp2[3] = "State";
								temp2[4] = "State_Code";
								temp2[5] = "City";
								temp2[6] = "City_Code";
								temp2[7] = "District";
								temp2[8] = "IFSC_Code";
								temp2[9] = "MICR_Code";
								temp2[10] = "Branch_Name";
								temp2[11] = "Branch_Address";
								temp2[12] = "Contact";
								temp2[13] = "Branch Identifier Code";
								temp2[14] = "Branch Identifier Name";
								temp2[15] = "Branch Identifier Value";
								temp2[16] = "Branch Identifier Code1";
								temp2[17] = "Branch Identifier Name1";
								temp2[18] = "Branch Identifier Value1";
								temp2[19] = "Branch Identifier Code2";
								temp2[20] = "Branch Identifier Name2";
								temp2[21] = "Branch Identifier Value2";
								temp2[22] = "IS_Active";
								temp2[23] = "Created By";
								temp2[24] = "Created Date";
								temp2[25] = "Updated By";
								temp2[26] = "Updated Date";
							
								reportDataExcel.add(temp2);
							}
						
							temp1[0]    =  ""+(i+1);
							temp1[1]    = temp[0] == null ? "" : temp[0];
							temp1[2]    = temp[1] == null ? "" : temp[1];
							temp1[3]	= temp[2] == null ? "" : temp[2];
							temp1[4]	= temp[3] == null ? "" : temp[3];
							temp1[5]	= temp[4] == null ? "" : temp[4];
							temp1[6]	= temp[5] == null ? "" : temp[5];
							temp1[7]	= temp[6] == null ? "" : temp[6];
							temp1[8]	= temp[7] == null ? "" : temp[7];
							temp1[9]	= temp[8] == null ? "" : temp[8];
							temp1[10]	= temp[9] == null ? "" : temp[9];
							temp1[11]	= temp[10] == null ? "" : temp[10];
							temp1[12]	= temp[11] == null ? "" : temp[11];
							temp1[13]	= temp[12] == null ? "" : temp[12];
							temp1[14]	= temp[13] == null ? "" : temp[13];
							temp1[15]	= temp[14] == null ? "" : temp[14];
							temp1[16]	= temp[15] == null ? "" : temp[15];
							temp1[17]	= temp[16] == null ? "" : temp[16];
							temp1[18]	= temp[17] == null ? "" : temp[17];
							temp1[19]	= temp[18] == null ? "" : temp[18];
							temp1[20]	= temp[19] == null ? "" : temp[19];
							temp1[21]	= temp[20] == null ? "" : temp[20];
							temp1[22]	= temp[21] == null ? "" : temp[21];
							temp1[23]	= temp[22] == null ? "" : temp[22];
							temp1[24]	= temp[23] == null ? "" : temp[23];
							temp1[25]	= temp[24] == null ? "" : temp[24];
							temp1[26]	= temp[25] == null ? "" : temp[25];
							temp1[27]	= temp[26] == null ? "" : temp[26];
						
							reportDataExcel.add(temp1);
						}
					}
					
					else if("Csv".equalsIgnoreCase(downloadType)) {
						//CSV Logic
						reportDataCsv.add("Bank_Id,Bank Name,Country_Code,State,State_Code,City,City_Code,District,IFSC_Code,MICR_Code,Branch_Name,Branch_Address,Contact,Branch Identifier Code,Branch Identifier Name,Branch Identifier Value,Branch Identifier Code1,Branch Identifier Name1,Branch Identifier Value1,Branch Identifier Code2,Branch Identifier Name2,Branch Identifier Value2,IS_Active,Created By,Created Date,Updated By,Updated Date");

						for(int i = 0; i < result.size(); i++)
						{
							temp = (String[])result.get(i);
							reportDataCsv.add((temp[0] == null ? "" : temp[0]) + "," + (temp[1] == null ? "" : temp[1]) + "," + (temp[2] == null ? "" : temp[2])
									+ "," + (temp[3] == null ? "" : temp[3]) + "," + (temp[4] == null ? "" : temp[4]) + "," + (temp[5] == null ? "" : temp[5])
									+ "," + (temp[6] == null ? "" : temp[6]) + "," + (temp[7] == null ? "" : temp[7]) + "," + (temp[8] == null ? "" : temp[8])
									+ "," + (temp[9] == null ? "" : temp[9]) + "," + (temp[10] == null ? "" : temp[10]) + "," + (temp[11] == null ? "" : temp[11])
									+ "," + (temp[12] == null ? "" : temp[12]) + "," + (temp[13] == null ? "" : temp[13]) + "," + (temp[14] == null ? "" : temp[14])
									+ "," + (temp[15] == null ? "" : temp[15]) + "," + (temp[16] == null ? "" : temp[16]) + "," + (temp[17] == null ? "" : temp[17])
									+ "," + (temp[18] == null ? "" : temp[18]) + "," + (temp[19] == null ? "" : temp[19]) + "," + (temp[20] == null ? "" : temp[20])
									+ "," + (temp[21] == null ? "" : temp[21]) + "," + (temp[22] == null ? "" : temp[22]) + "," + (temp[23] == null ? "" : temp[23])
									+ "," + (temp[24] == null ? "" : temp[24]) + "," + (temp[25] == null ? "" : temp[25]) + "," + (temp[26] == null ? "" : temp[26]));
						}
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in exportViewDownloadData", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", t, Logger.CRITICAL);
			}
			finally
			{
				params 		= null;
				paramTypes 	= null;	
				query 		= null;
			}

			if("Excel".equalsIgnoreCase(downloadType))
				return reportDataExcel;
			else if("Csv".equalsIgnoreCase(downloadType))
				return reportDataCsv;
			else
				return result;
		}

			public HSSFWorkbook downloadFileExcel(ArrayList data, String fileName)
			{
				HSSFWorkbook hwbDwnld=new HSSFWorkbook();
			
				try
				{
					if (data!= null && data.size()>0)
					{
						hwbDwnld = writeToFileExcel(data, fileName);
					}
					else
					{
						Logger.log("No Record Found for data : " + data, "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", null, Logger.CRITICAL);
					}
				}
				catch (Throwable t)
				{
					Logger.log("Error in downloadFileExcel :: process resultData", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", t, Logger.CRITICAL);
				}

				data = null;
				return hwbDwnld;
			}

			public HSSFWorkbook writeToFileExcel(ArrayList data, String fileName)
			{	
				HSSFWorkbook hwb=new HSSFWorkbook();

				try
				{
					HSSFCellStyle style1 = hwb.createCellStyle();
					HSSFFont font1 = hwb.createFont();

					HSSFCellStyle style2 = hwb.createCellStyle();
					
					HSSFCellStyle style3 = hwb.createCellStyle();
					
					HSSFSheet sheet =  hwb.createSheet(fileName);
					//set 1st row 1st column selected
					sheet.showInPane((short)0, (short)0);
					int d=0, columnCount=0;
					if(data != null && data.size() >= 1)
					{
						for(int x =0; x < data.size(); x++)
						{
							String [] temp	= (String [])data.get(x);
							HSSFRow rowhead3=   sheet.createRow(d++);
							
							columnCount = temp.length;
							//Logger.log("columnCount : " + columnCount, "downloadExcelCsv.jsp", "downloadExcelCsv", null, Logger.INFO);
							for (int i=0; i<columnCount; i++)
							{
								HSSFCell cell03 = rowhead3.createCell(i);
								if(d==1)
								{
									HSSFCellStyle cellStyle = hwb.createCellStyle();
									cell03.setCellStyle(cellStyle);
									cell03.setCellStyle(cellStyle);
								}
								//Logger.log("temp"+i+" : " + temp[i], "downloadExcelCsv.jsp", "downloadExcelCsv", null, Logger.INFO);
								cell03.setCellValue(temp[i]);
							}
						}
						for(short col=0; col<columnCount; col++)
							sheet.autoSizeColumn(col);			
						sheet.setSelected(true);
					}
				}
				catch (Exception ex)
				{ 
				  Logger.log("Error in creating FileExcel :: ", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", ex, Logger.CRITICAL);
				} 
				return hwb;
			}
			
		/*	public ArrayList getGroupFileDownloadDaemonRequestDtls(String groupId,String originCountryCode,String bankId, String downloadFor)
			{
				ArrayList<Object> params		= new ArrayList<Object>();
				ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
				ArrayList result 				= new ArrayList();
				StringBuffer query 				= new StringBuffer();

				query.append(" SELECT                   "); 
				query.append("	    bankId	,			");  //0
				query.append("	    processingStatus	");  //1
				query.append(" FROM						");
				query.append(" GroupFileDownloadDtls a	");
				query.append(" WHERE					");
				query.append("	originCountryCode = ?   ");
				query.append(" AND    a.bankId = ?	    ");
				query.append(" AND processingStatus = 'P'	"); 
				query.append(" AND downloadFor = ?		");
				query.append(" AND isActive = 'Y'		");
				
				params.add(originCountryCode);
				paramTypes.add(0);
				
				params.add(bankId);
				paramTypes.add(0);
				
				params.add(downloadFor);
				paramTypes.add(0);

				try
				{
					result = repository.getRepositoryItems(query, params, paramTypes, groupId);
					
					Logger.log("getGroupFileDownloadDaemonRequestDtls"+query +"\n params "+params+"\n result::"+result, "GroupDownloadFileDaemon.java","GroupDownloadFileDaemon", null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupFileDownloadDaemonRequestDtls", "GroupDownloadFileDaemon.java", "GroupDownloadFileDaemon", t, Logger.CRITICAL,groupId);
				}
				finally
				{
					query       = null;
					params      = null;
					paramTypes  = null;
				}

				return result;
			}  */
}
