package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.Base64;

import com.microsoft.azure.storage.CloudStorageAccount;
import com.microsoft.azure.storage.blob.CloudBlobClient;
import com.microsoft.azure.storage.blob.CloudBlobContainer;
import com.microsoft.azure.storage.blob.CloudBlockBlob;
import com.microsoft.azure.storage.blob.ListBlobItem;

public class AzureStorage {

	// Avenues account
	
//		String sasToken = "?sv=2020-02-10&ss=bfqt&srt=sco&sp=rwdlacuptfx&se=2021-08-06T18:07:53Z&st=2021-06-06T10:07:53Z&spr=https,http&sig=Oocg%2Bl%2BeeSUwcF7xWrWf7cJYerpkvzwKLAWi8%2FxSQ%2Bg%3D ";
	
	private String ACCOUNTNAME = null;
	private String CONTAINERNAME = null;
	private String SASTOKEN = null;

	
	CloudStorageAccount storageAccount;
	CloudBlobClient blobClient = null;
	CloudBlobContainer container = null;

	public AzureStorage() {
		this.CONTAINERNAME = EnvProperties.getPropertyValue("AZURE_CONTAINERNAME");
		this.SASTOKEN = EnvProperties.getPropertyValue("AZURE_SASTOKEN");
		this.ACCOUNTNAME = EnvProperties.getPropertyValue("AZURE_ACCOUNTNAME");
		
		if(isEmpty(this.CONTAINERNAME) || isEmpty(this.CONTAINERNAME)) {
			throw new RuntimeException("Azure storage properties not defined");
		}
	}


	public boolean uploadFile(String fileName, String location, String base64, String groupId) {
		
		try{
			byte[] imgStream = Base64.getDecoder().decode(base64);
			File tempFile = File.createTempFile("upload", ".jpeg");
			
			FileOutputStream output = new FileOutputStream(tempFile);
			output.write(imgStream);
			output.close();

			return uploadFile(fileName, location, tempFile,groupId);
			
		}catch (Exception e) {
			Logger.log("Error in File upload at :"+location + fileName, "AzureStorage.java" ,"AzureStorage", e, Logger.CRITICAL);
			return false;
		}

	}

	
	public boolean uploadFile(String fileName, String location, File file, String groupId) {
		
		try {

			String storageConnectionString = "DefaultEndpointsProtocol=https;" + "AccountName="+ACCOUNTNAME+";"+ "SharedAccessSignature=" + SASTOKEN;
			
			
			storageAccount = CloudStorageAccount.parse(storageConnectionString);
			blobClient = storageAccount.createCloudBlobClient();
			container = blobClient.getContainerReference(CONTAINERNAME);
			
			CloudBlockBlob blob = container.getBlockBlobReference(location + fileName);
			
			Logger.log("Container .. " + container.getName(), "AzureStorage.java" ,"AzureStorage", null, Logger.INFO);
			Logger.log("Uploading file" + file.getAbsolutePath(), "AzureStorage.java" ,"AzureStorage", null, Logger.INFO);
			
			blob.uploadFromFile(file.getAbsolutePath());
			
			Logger.log("File upload finished at :"+location + fileName, "AzureStorage.java" ,"AzureStorage", null, Logger.INFO);
			return true;
		
		} catch (Exception e) {
			Logger.log("Error in File upload at :"+location + fileName, "AzureStorage.java" ,"AzureStorage", e, Logger.CRITICAL);
			return false;
		}
		
	}

	public void listAllBlobs() {		
		//List All files in container
		try {
			
			String storageConnectionString = "DefaultEndpointsProtocol=https;" + "AccountName="+ACCOUNTNAME+";"+ "SharedAccessSignature=" + SASTOKEN;
			
			storageAccount = CloudStorageAccount.parse(storageConnectionString);
			blobClient = storageAccount.createCloudBlobClient();
			container = blobClient.getContainerReference(CONTAINERNAME);
			
			Logger.log("Listing all blobs in  container " , "AzureStorage.java" ,"AzureStorage", null, Logger.INFO);
			for (ListBlobItem item : container.listBlobs()) {
				Logger.log("URI of blobs" + item.getUri(), "AzureStorage.java" ,"AzureStorage", null, Logger.INFO);
			}

		}catch (Exception e) {
			Logger.log("Error getting Files at :"+CONTAINERNAME, "AzureStorage.java" ,"AzureStorage", e, Logger.CRITICAL);
		}
	}


	public boolean downloadToFile(String azureLocation, String fileName, String localPath, String groupId) {
		
		try {
			String storageConnectionString = "DefaultEndpointsProtocol=https;" + "AccountName="+ACCOUNTNAME+";" + "SharedAccessSignature=" + SASTOKEN;
			
			storageAccount = CloudStorageAccount.parse(storageConnectionString);
			blobClient = storageAccount.createCloudBlobClient();
			container = blobClient.getContainerReference(CONTAINERNAME);

			
			CloudBlockBlob blob = container.getBlockBlobReference(azureLocation + fileName);

			blob.downloadToFile(localPath + fileName);
			
			return true;
		} catch (Exception e) {
			Logger.log("Error downloading File from :"+ azureLocation, "AzureStorage.java" ,"AzureStorage", e, Logger.CRITICAL);
			return false;
		}
	}
	
	public String downloadToBase64(String azureLocation, String fileName, String extension, String groupId) {
		
		try {
			String storageConnectionString = "DefaultEndpointsProtocol=https;" + "AccountName="+ACCOUNTNAME+";" + "SharedAccessSignature=" + SASTOKEN;
			
			storageAccount = CloudStorageAccount.parse(storageConnectionString);
			blobClient = storageAccount.createCloudBlobClient();
			container = blobClient.getContainerReference(CONTAINERNAME);

			
			CloudBlockBlob blob = container.getBlockBlobReference(azureLocation + fileName);
			
			File tempFile = File.createTempFile("download", extension);
			
			blob.downloadToFile(tempFile.getAbsolutePath());
			
				
			byte[] bytes = Files.readAllBytes(tempFile.toPath());
			
			String encodeToString = Base64.getEncoder().encodeToString(bytes);
			return encodeToString.trim();
			
		} catch (Exception e) {
			Logger.log("Error downloading File from :"+ azureLocation, "AzureStorage.java" ,"AzureStorage", e, Logger.CRITICAL);
			return null;
		}	
		
	}

	private boolean isEmpty(String prop) {
		if(null == prop || "".equals(prop)) {
			return true;
		}
		return false;
	}
}
