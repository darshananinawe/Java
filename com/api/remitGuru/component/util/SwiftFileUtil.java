package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class SwiftFileUtil {
	
	SQLRepository repository;
	
	public SwiftFileUtil(){

		repository = new SQLRepository();
	}
	
	public String read950Data(String groupId , String mt950Data)
	{
		
		ArrayList fileData = new ArrayList();
		int insRes	= -1;
		String msg = "" , sFileId = "" ;
		
		String strgroupId = "IUK" ; 

		fileData.add(strgroupId);	//0
		fileData.add(mt950Data);	//1
		fileData.add("USD 950 Statement dated 12.02.21.txt");	//2
		fileData.add("-7");	//3
		fileData.add("1234567890");	//4
						
		try			
		{
			insRes = addMTSwiftFile(fileData);
		}
		catch(Throwable t)
		{
			Logger.log(" Error: Record Not Added  by addMTSwiftFile  : " + t, "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
		}
		
		if(insRes > 0)
		{
			msg = "success";
			
			sFileId = String.valueOf(insRes);
		}
			
		Logger.log(" msg : " + msg + " insRes : " + insRes + " sFileId : " + sFileId , "SwiftFileUtil.java", "SwiftFileUtil", null, Logger.INFO);
			
		ArrayList<ArrayList> statementData = new ArrayList<ArrayList>();
		
		try
		{
			statementData = readContent2(mt950Data);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling readContent2", "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
		}
		
		Logger.log("raw data : " + statementData, "SwiftFileUtil.java", "SwiftFileUtil", null, Logger.INFO);
		
		ArrayList<String[]> tabData = new ArrayList<String[]>();
		
		try
		{
			tabData = getColumnwiseData(statementData);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getColumnwiseData", "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
		}
			
		Logger.log("formulated data : " + tabData, "SwiftFileUtil.java", "SwiftFileUtil", null, Logger.INFO);
		
		if(tabData != null && tabData.size() > 0)
		{
			String bookedFunds = "" ;
			int result	= -1;
			
			msg = "" ;
			
			if(null != tabData && tabData.size()>0)
			{
				for(int i=0; i<tabData.size(); i++)
				{
					String temp1[] = (String[])tabData.get(i);

					String valueDate = "", entryDate = "",fundsCode = "",  code ="",  reference  ="" ,amount = "",flag = "",refNo = "",Name = "",txnRefNo = "" ,AccIdentityNo = "" ,bookedDate = "" ,currencyCode = "" ,bookedAmount = "";
					
					valueDate		= temp1[0] 	== null ? "" : temp1[0];
					entryDate		= temp1[1] 	== null ? "" : temp1[1];
					fundsCode		= temp1[2] 	== null ? "" : temp1[2];
					code			= temp1[3] 	== null ? "" : temp1[3];
					reference		= temp1[4] 	== null ? "" : temp1[4];
					amount			= temp1[5] 	== null ? "" : (temp1[5].replace("#","")).replace(",",".");
					flag			= temp1[6] 	== null ? "" : temp1[6];
					refNo			= temp1[7] 	== null ? "" : temp1[7];
					Name			= temp1[8] 	== null ? "" : temp1[8];
					txnRefNo		= temp1[9] 	== null ? "" : temp1[9];
					AccIdentityNo	= temp1[10] == null ? "" : temp1[10];
					bookedDate		= temp1[11] == null ? "" : temp1[11];
					currencyCode	= temp1[12] == null ? "" : temp1[12].split(" ")[0];
					bookedAmount	= temp1[13] == null ? "" : (temp1[13].replace("#","")).replace(",",".");

					Logger.log(" tabData : " + tabData.size()+"\n valueDate : " + valueDate +"\n entryDate : "+entryDate+"\n fundsCode : "+fundsCode+"\n code : "+code+"\n reference : "+reference+"\n amount : "+amount+"\n flag : "+flag+"\n refNo : "+refNo+"\n Name : "+Name+"\n txnRefNo : "+txnRefNo+"\n AccIdentityNo : "+AccIdentityNo+"\n bookedDate : "+bookedDate+"\n currencyCode : "+currencyCode+"\n bookedAmount : "+bookedAmount, "SwiftFileUtil.java", "SwiftFileUtil", null, Logger.INFO);
			
					ArrayList insData = new ArrayList();
					
					insData.add(strgroupId);//0 
					insData.add(sFileId);//
					insData.add("");//2 sender
					insData.add("");//3 receiver
					insData.add(entryDate.trim());//4
					insData.add(txnRefNo.trim());//5
					insData.add(AccIdentityNo.trim());//6
					insData.add(currencyCode.trim());//7
					insData.add(valueDate.trim());//8
					insData.add(fundsCode.trim());//9
					insData.add(code.trim());//10
					insData.add(reference.trim());//11
					insData.add(amount.trim());//12
					insData.add(flag.trim());//13
					insData.add(refNo);//14 
					insData.add(Name.trim());//15
					insData.add(bookedAmount.trim());//16
					insData.add(bookedDate.trim());//17
					insData.add("-7");	//18
					insData.add("1234567890");	//19
								
					try			
					{
						result = addMTSwiftDtls(insData);
					}
					catch(Throwable t)
					{
						Logger.log(" Error: Record Not Added  by addMTSwiftDtls  : " + t, "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
					}
				}
			}
				
			if(result == -9)
			{
				msg = "duplicate";
			}
			else 
			{
				if(result == -1)
				{
					msg = "fail";				
				}
				else
				{
					msg = "success";
				}
			}
				
			Logger.log(" msg : " + msg , "SwiftFileUtil.java", "SwiftFileUtil", null, Logger.INFO);
		}
		return msg;
	}
	
	public int addMTSwiftDtls(ArrayList insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;

		try
		{
			insQry.append(" INSERT INTO MTSwiftDetails	 (		");
			insQry.append("		groupId     ,					");//0
			insQry.append("		sFileId     ,					");//0
			insQry.append("		sender     ,					");//1
			insQry.append("		receiver     ,					");//2
			insQry.append("		Send_Recv_Date ,				");//3
			insQry.append("		txnRefNo ,						");//4
			insQry.append("		accIdentityNo ,					");//5
			insQry.append("		currencyCode ,					");//6
			insQry.append("		valueDate ,						");//7
			insQry.append("		FundCode ,						");//8
			insQry.append("		code ,							");//9
			insQry.append("		Reference ,						");//10
			insQry.append("		amount ,						");//11
			insQry.append("		flag ,							");//12
			insQry.append("		ReferenceNo ,					");//13
			insQry.append("		name ,							");//14
			insQry.append("		bookedAmount ,					");//15
			insQry.append("		bookedDate ,					");//16
			insQry.append("		payModeType ,					");//
			insQry.append("		createdBy  ,					");//17
			insQry.append("		createdUlId	,					");//18
			insQry.append("		createdDate  					");
			insQry.append("		) VALUES (						");
			insQry.append("		? , 							");
			insQry.append("		? , 							");
			insQry.append("		? , 							");
			insQry.append("		? , 							");
			insQry.append("		? , 							");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		? ,								");
			insQry.append("		GETDATE() )						");
			
			params.add((String)insData.get(0));
			paramTypes.add(0);
			params.add((String)insData.get(1));
			paramTypes.add(0);
			params.add((String)insData.get(2));
			paramTypes.add(0);
			params.add((String)insData.get(3));
			paramTypes.add(0);
			params.add((String)insData.get(4));
			paramTypes.add(0);
			params.add((String)insData.get(5));
			paramTypes.add(0);
			params.add((String)insData.get(6));
			paramTypes.add(0);
			params.add((String)insData.get(7));
			paramTypes.add(0);
			params.add((String)insData.get(8));
			paramTypes.add(0);
			params.add((String)insData.get(9));
			paramTypes.add(0);
			params.add((String)insData.get(10));
			paramTypes.add(0);
			params.add((String)insData.get(11));
			paramTypes.add(0);
			params.add((String)insData.get(12));
			paramTypes.add(0);
			params.add((String)insData.get(13));
			paramTypes.add(0);
			params.add((String)insData.get(14));
			paramTypes.add(0);
			params.add((String)insData.get(15));
			paramTypes.add(0);
			params.add((String)insData.get(16));
			paramTypes.add(0);
			params.add((String)insData.get(17));
			paramTypes.add(0);
			params.add("NOSTRO");
			paramTypes.add(0);
			params.add((String)insData.get(18));
			paramTypes.add(0);
			params.add((String)insData.get(19));
			paramTypes.add(0);
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insData.get(0));
				
				Logger.log(" addMTSwiftDtls insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "SwiftFileUtil.java", "SwiftFileUtil", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addMTSwiftDtls inner ", "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addMTSwiftDtls outer", "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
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

	public int addMTSwiftFile(ArrayList insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;

		try
		{
			insQry.append(" INSERT INTO MTSwiftFile	 (			");
			insQry.append("		groupId     ,					");
			insQry.append("		content     ,					");
			insQry.append("		fileName ,						");
			insQry.append("		createdBy ,						");
			insQry.append("		createdUlId ,					");
			insQry.append("		createdDate 					");
			insQry.append("		) VALUES (						");
			insQry.append("		? , 							");
			insQry.append("		? , 							");
			insQry.append("		? , 							");
			insQry.append("		? , 							");
			insQry.append("		? , 							");
			insQry.append("		GETDATE() )						");
			
			params.add((String)insData.get(0));
			paramTypes.add(0);
			params.add((String)insData.get(1));
			paramTypes.add(0);
			params.add((String)insData.get(2));
			paramTypes.add(0);
			params.add((String)insData.get(3));
			paramTypes.add(0);
			params.add((String)insData.get(4));
			paramTypes.add(0);
			
			try
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType( (String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,  (String)insData.get(0), new String [] { "SFILEID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
				
				Logger.log(" addMTSwiftFile insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "SwiftFileUtil.java", "SwiftFileUtil", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addMTSwiftFile inner ", "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addMTSwiftFile outer", "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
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

	public ArrayList<ArrayList> readContent2(String fileContent)
	{
		ArrayList<ArrayList> statementData = new ArrayList<ArrayList>();
		ArrayList<String> statementLineData = new ArrayList<String>();
		try
		{
			String sp = "61:", ep = "62M:";
			boolean startFlag = false, endFlag = false, readStartFlag = false;;
			String trSp = "20:"; boolean trFlag = false; String txnRef = "";
			String aiSp = "25:"; boolean aiFlag = false; String accIdn = "";
			String currentLine = "", reqLines = "";
			
			String obSp = "60M:"; boolean obFlag = false; 
				String  obDate= "", obCurrency = "", obAmount = "";
			
			String cbSp = "62M:"; boolean cbFlag = false; 
				String  cbDate= "", cbCurrency = "", cbAmount = "";
			
			String[] lines = fileContent.split("\\r?\\n", -1);
			for(int i=0; i<lines.length; i++)
			{
				currentLine = lines[i];
				
				if(currentLine.trim().startsWith(ep)) {
					Logger.log("index : " + i + " and end point : " + currentLine, "SwiftFileUtil.java", "SwiftFileUtil", null, Logger.INFO);
					endFlag = true;
					startFlag = false;
					readStartFlag = true;
					//statementData.add(txnRef+accIdn+reqLines);
					//statementLineData.add(reqLines);
					
					/*statementLineData.add(reqLines);
					statementLineData.add(txnRef);
					statementLineData.add(accIdn);
					statementLineData.add(obDate);
					statementLineData.add(obCurrency);
					statementLineData.add(obAmount);
					statementLineData.add(cbDate);
					statementLineData.add(cbCurrency);
					statementLineData.add(cbAmount);
					statementData.add(statementLineData);
					statementLineData = new ArrayList<String>();
					reqLines = "";*/
					//continue;
				}
				
				if(obFlag) {
					
					obDate = getLineData(currentLine, "Date", obDate);
					obCurrency = getLineData(currentLine, "Currency", obCurrency);
					obAmount = getLineData(currentLine, "Amount", obAmount);
					
					if(currentLine.trim().startsWith(sp)) {
						obFlag = false;
					}
				}
				if(currentLine.trim().startsWith(obSp)) {
					obFlag = true;
					obDate = "";
					obCurrency = "";
					obAmount = "";
				}
				
				if(cbFlag) {
					
					cbDate = getLineData(currentLine, "Date", cbDate);
					cbCurrency = getLineData(currentLine, "Currency", cbCurrency);
					cbAmount = getLineData(currentLine, "Amount", cbAmount);
					
					if(currentLine.trim().startsWith("Amount")) {
						//cbFlag = false;
						statementLineData.add(reqLines);
						statementLineData.add(txnRef);
						statementLineData.add(accIdn);
						statementLineData.add(obDate);
						statementLineData.add(obCurrency);
						statementLineData.add(obAmount);
						statementLineData.add(cbDate);
						statementLineData.add(cbCurrency);
						statementLineData.add(cbAmount);
						statementData.add(statementLineData);
						statementLineData = new ArrayList<String>();
						reqLines = "";
					}
				}
				if(currentLine.trim().startsWith(cbSp)) {
					cbFlag = true;
					cbDate = "";
					cbCurrency = "";
					cbAmount = "";
				}
				
				
				if(trFlag) {
					txnRef = "";
					txnRef = txnRef + currentLine.trim();
					trFlag = false;
				}
				
				if(currentLine.trim().startsWith(trSp)) {
					trFlag = true;
				}
				
				if(aiFlag) {
					accIdn = "";
					accIdn = accIdn + currentLine.trim();
					aiFlag = false;
				}
				
				if(currentLine.trim().startsWith(aiSp)) {
					aiFlag = true;
				}
				
				if(startFlag && !endFlag) 
				{
					//reqLines = reqLines + currentLine.trim();
					
					if(currentLine.contains("#"))
					{
						if(!readStartFlag)
						{
							readStartFlag = true;
							reqLines = reqLines + currentLine.trim();
							//first satement line
						}
						else
						{
							//statementData.add(txnRef+accIdn+reqLines);
							statementLineData.add(reqLines);
							statementLineData.add(txnRef);
							statementLineData.add(accIdn);
							statementLineData.add(obDate);
							statementLineData.add(obCurrency);
							statementLineData.add(obAmount);
							statementLineData.add(cbDate);
							statementLineData.add(cbCurrency);
							statementLineData.add(cbAmount);
							statementData.add(statementLineData);
							statementLineData = new ArrayList<String>();
							reqLines = "";
							reqLines = reqLines + currentLine.trim();
						}
					}
					else
					{
						reqLines = reqLines + currentLine.trim();
					}
				}
				
				if(currentLine.trim().startsWith(sp)) {
					
					
					i = i+1;
					startFlag = true;
					endFlag = false;
					continue;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while readContent2", "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
		}
		return statementData;
	}

	public ArrayList<String[]> getColumnwiseData(ArrayList<ArrayList> statementData)
	{
		ArrayList<String[]> tabData = new ArrayList<String[]>();
		try
		{
			if(null != statementData && statementData.size() >0)
			{
				for(int i=0; i<statementData.size(); i++)
				{
					ArrayList<String> statementDatLine = statementData.get(i);
					String rowData = statementDatLine.get(0);
					if(rowData.length() < 81) //107
						continue;
					
					String temp[] = new String[17];
					
					temp[0] = rowData.substring(0, 6);
					temp[1] = rowData.substring(6, 12);
					temp[2] = rowData.substring(12, 14);
					if("".equals(temp[2].trim())) 
					{
						temp[3] = rowData.substring(14, 18);
						temp[4] = rowData.substring(18, 45);
						temp[5] = rowData.substring(45, 64);
						temp[6] = rowData.substring(64, 65);
						temp[8] = rowData.substring(65, 83);
						temp[7] = rowData.substring(83, (rowData.length()));
					}
					else
					{
						temp[3] = rowData.substring(14, 18);
						temp[4] = rowData.substring(18, 45);
						temp[5] = rowData.substring(45, 64);
						temp[6] = rowData.substring(64, 65);
						temp[7] = rowData.substring(65, 81);
						temp[8] = rowData.substring(81, (rowData.length()));
					}
					
					temp[9] = statementDatLine.get(1);//txnRef
					temp[10] = statementDatLine.get(2);//accIdn
					temp[11] = statementDatLine.get(3);//openBal Date
					temp[12] = statementDatLine.get(4);//openBal Currency
					temp[13] = statementDatLine.get(5);//openBal Amount
					
					temp[14] = statementDatLine.get(6);//closeBal Date
					temp[15] = statementDatLine.get(7);//closeBal Currency
					temp[16] = statementDatLine.get(8);//closeBal Amount
					
					tabData.add(temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR in getColumnwiseData()", "SwiftFileUtil.java", "SwiftFileUtil", t, Logger.CRITICAL);
		}
		return tabData;
	}
		
	public String getLineData(String currentLine, String chkString, String curValue)
	{
		String data = "";
		
		if(currentLine.trim().startsWith(chkString)) {
			data = "";
			//obDate = currentLine.trim();
			
			if(currentLine.trim().contains(":")) {
				data = currentLine.trim().split(":")[1].trim();
			} else {
				data = currentLine.trim();
			}
		}
		
		return (!"".equals(data) ? data : curValue);
	}
}
	

