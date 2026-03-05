package com.api.remitGuru.component.domain;

import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class CreateDisbursementFileRTGS extends CreateDisbursementFile {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public CreateDisbursementFileRTGS(){

		repository = new SQLRepository();
	}
	
	public String downloadFile(ArrayList fileGenerateInfo)
	{
		ArrayList disbursementData = new ArrayList();
		StringBuffer file 		   = null;
		
		try
		{
			disbursementData = getDisbursementFileData(fileGenerateInfo);
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: getTransferFileData()", "CreateDisbursementFileRTGS.java", "CreateDisbursementFileRTGS", t, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
		}
		
		try
		{
			if(disbursementData!= null && disbursementData.size() >0)
			{
				file = new StringBuffer();
				file.append("IFSC Code|Amount|Ordering Customer|Benificiary / Ac no|Bank Name/Branch|Payment Details| REF No|");
				file.append("\r\n");

				for (int iLoop=0; iLoop < disbursementData.size() ;iLoop++)
				{
					String [] temp = (String[])disbursementData.get(iLoop);
					
					file.append(temp[40]);
					file.append("|");
					
					if (temp[5].indexOf(".") == -1)
					{
						temp[5] = temp[5]+".00";
					}
					
					file.append(temp[5]);
					file.append("|");
					file.append(temp[2]).append(" ").append(temp[3]).append(" Inward NRE Remittance");
					file.append("|");
					file.append(temp[32]).append(" ").append(temp[33]).append(" / Ac-").append(temp[39]);
					file.append("|");
					file.append(temp[38]).append(" /").append(temp[40]);
					file.append("|||");
					file.append(temp[0]);
					file.append("|");

					if ((iLoop + 1) != disbursementData.size())
					{
						file.append("\r\n");
					}
					else
					{
						file.append("\r");
					}
				}
			}
			else
			{
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "CreateDisbursementFileRTGS.java", "CreateDisbursementFileRTGS", null, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: process disbursementData", "CreateDisbursementFileRTGS.java", "CreateDisbursementFileRTGS", t, Logger.CRITICAL,(String) fileGenerateInfo.get(0));
		}

		disbursementData = null;

		return file.toString();
	}

}
