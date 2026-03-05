package com.demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class TestJumio {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		jumioDocSave("RG","111111");
		
		String s = "{\"idExpiry\":\"\",\"idType\":\"id_card\",\"idDob\":\"1996-02-22\" ,\"idCheckSignature\":\"ok\",\"idCheckDataPositions\":\"ok\",\"idCheckHologram\":\"ok\",\"idCheckMicroprint\":\"ok\",\"idCheckDocumentValidation\":\"ok\",\"idScanSource\":\"web_cam\",\"idFirstName\":\"darshana dinesh\",\"jumioIdScanReference\":\"52ffd2f6-5860-416c-8ec2-d58abec9b9f1\",\"idScanImage\":\"https://lon.netverify.com/recognition/v1/idscan/52ffd2f6-5860-416c-8ec2-d58abec9b9f1/front\",\"idScanStatus\":\"success\",\"idNumber\":\"257182651131\",\"idScanImageBackside\":\"https://lon.netverify.com/recognition/v1/idscan/52ffd2f6-5860-416c-8ec2-d58abec9b9f1/back\",\"callbackDate\":\"2021-06-04t11:13:45.609z\",\"idCountry\":\"ind\",\"verificationStatus\":\"approved_verified\",\"transactionDate\":\"2021-06-04t11:05:45.291z\",\"merchantIdScanReference\":\"52ffd2f6-5860-416c-8ec2-d58abec9b9f1\",\"idCheckSecurityFeatures\":\"ok\",\"idCheckMRZcode\":\"n/a\",\"firstAttemptDate\":\"2021-06-04t11:10:36.020z\",\"clientIp\":\"103.66.96.230\",\"callBackType\":\"netverifyid\",\"idLastName\":\"ninawe\"}";
	}

	public static void jumioDocSave(String strGroupId , String userId)
	{
		ArrayList jumioData = new ArrayList();
		ArrayList callBackList = new ArrayList();
		List parentHeaderList = null;
		ArrayList parentDataList = new ArrayList();
		
		ArrayList DataList = new ArrayList();
		Map responseHm = null;
		
		String callbackResponse = "", idCountry= "",verificationStatus = "", idCheckSecurityFeatures = "",idCheckMRZcode = "",idLastName = "", callBackVal = "", idScanStatus = "" ;	

		//jumioData = getJumioResponseDetails(strGroupId, userId);
		
		//if(jumioData != null && jumioData.size() > 0)
		{
			//for(int x = 0; x < jumioData.size(); x++)
			{
				//String [] temp			= (String [])jumioData.get(x);
				callbackResponse		= "{\"idExpiry\":\"\",\"idType\":\"id_card\",\"idDob\":\"1991-05-09\" ,\"idCheckSignature\":\"ok\",\"idCheckDataPositions\":\"ok\",\"idCheckHologram\":\"ok\",\"idCheckMicroprint\":\"ok\",\"idCheckDocumentValidation\":\"ok\",\"idScanSource\":\"web_upload\",\"idFirstName\":\"rahul\",\"jumioIdScanReference\":\"db3ab0d3-3eca-4fff-b75b-64cd5d090573\",\"idScanImage\":\"https://lon.netverify.com/recognition/v1/idscan/db3ab0d3-3eca-4fff-b75b-64cd5d090573/front\",\"idScanStatus\":\"success\",\"idNumber\":\"225491984725\",\"idScanImageBackside\":\"https://lon.netverify.com/recognition/v1/idscan/db3ab0d3-3eca-4fff-b75b-64cd5d090573/back\",\"callbackDate\":\"2021-04-09t12:57:48.262z\",\"idCountry\":\"ind\",\"verificationStatus\":\"approved_verified\",\"transactionDate\":\"2021-04-09t12:47:54.790z\",\"merchantIdScanReference\":\"db3ab0d3-3eca-4fff-b75b-64cd5d090573\",\"idCheckSecurityFeatures\":\"ok\",\"idCheckMRZcode\":\"n/a\",\"firstAttemptDate\":\"2021-04-09t12:55:19.077z\",\"clientIp\":\"103.66.96.230\",\"callBackType\":\"netverifyid\",\"idLastName\":\"injamuri\"}";				

				if(callbackResponse != null)
				{
					callBackList.add(callbackResponse);					
				}
				
			//	System.out.println("callbackResponse :"+callbackResponse);
			}
			
			
			if(callbackResponse != null && callBackList.size() > 0)
			{
				parentHeaderList = new ArrayList();
				for(int j=0; j < callBackList.size(); j++)
				{
					callBackVal = (String)callBackList.get(j);

					if(!callBackVal.equals(""))
					{
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				
						ArrayList reqData = new ArrayList();
						reqData.add(callBackVal);

						responseHm = trjsonp.readJSONRequestData(reqData);

						Iterator iter = responseHm.entrySet().iterator();
						String headerDetails = null;
						String headerVal = null;
						
						while (iter.hasNext()) {
							Map.Entry mEntry = (Map.Entry) iter.next();
							
							if(mEntry.getKey().equals("idType"))
							{
								headerVal = (String)mEntry.getValue();

								if(headerVal.equals("passport"))
								{
									headerDetails = headerVal;
								}
		
								else if(headerVal.equals("driving_license"))
								{
									headerDetails = headerVal;
								}
								else
								{
									headerDetails = "Document";
								}
							}	
						}

						Iterator iter1 = responseHm.entrySet().iterator();
						HashMap<String, String> respMap = new HashMap<String, String>();
						while (iter1.hasNext()) 
						{
							Map.Entry mEntry = (Map.Entry) iter1.next();
							
							if(mEntry.getKey().equals("idScanImageBackside") || mEntry.getKey().equals("idScanImage")   || mEntry.getKey().equals("idScanImageFace"))
							{
								String jumioPath = (String) mEntry.getValue(); // send to update in db
								
								//System.out.println("jumioPath :"+jumioPath);
								String strImageName = null;
								String strJumioScanId = null;

								if(!jumioPath.equals(""))
								{
									String[] temp = jumioPath.split("/");
									strJumioScanId = temp[6] == null ? "" : temp[6]+"/"+temp[7];
									strImageName = temp[6] + "-" + temp[7]+".png";
								}
								
								
								
								respMap.put("strJumioScanId", strJumioScanId);
								respMap.put("strImageName", strImageName);
							
								System.out.println("jumio :"+jumioPath);
								 
								System.out.println("strJumioScanId :"+strJumioScanId);
								System.out.println("strImageName :"+strImageName);
								
								
							}
				}
						System.out.println(respMap);
						
			}
		}
		///else
		{
			
		}
		
	}
		}
		
		
}
}
