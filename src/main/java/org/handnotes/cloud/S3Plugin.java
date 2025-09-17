package org.handnotes.cloud;

import org.handnotes.utils.ImageProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;


@Service
public class S3Plugin {

    private final S3Client s3Client;
    private final AWSClientConfig awsClientConfig;
    private final ImageProcessor processor;

    @Value("${aws.urlExpiration}")
    protected long millisTime;

    public S3Plugin(S3Client s3Client, AWSClientConfig awsClientConfig, ImageProcessor processor) {
        this.s3Client = s3Client;
        this.awsClientConfig = awsClientConfig;
        this.processor = processor;
    }

    public String uploadImages(MultipartFile file) throws SdkException {
        System.out.println("Trying to upload file to aws...");
        File localFile = convertMultipartFileToFile(file);
        System.out.println(localFile);
        if(localFile != null){
            try{
                File smallFile = processor.compressImage(localFile);
                
                // Upload original file
                PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                        .bucket(awsClientConfig.getBucketName())
                        .key(file.getOriginalFilename())
                        .build();
                
                PutObjectResponse response = s3Client.putObject(
                        putObjectRequest,
                        RequestBody.fromFile(localFile));
                
                // Upload small file
                PutObjectRequest putSmallObjectRequest = PutObjectRequest.builder()
                        .bucket(awsClientConfig.getBucketName())
                        .key("SMALL_" + file.getOriginalFilename())
                        .build();
                
                PutObjectResponse responseSmall = s3Client.putObject(
                        putSmallObjectRequest,
                        RequestBody.fromFile(smallFile));

                boolean deleted = localFile.delete();
                deleted = (deleted && smallFile.delete());

            }catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        return file.getOriginalFilename();
    }

    public String createSignedUrl(String keyName){
        try (S3Presigner presigner = S3Presigner.create()) {
            // Convert milliseconds to seconds for SDK v2
            long durationInSeconds = millisTime / 1000;
            
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(awsClientConfig.getBucketName())
                    .key(keyName)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofSeconds(durationInSeconds))
                    .getObjectRequest(getObjectRequest)
                    .build();

            PresignedGetObjectRequest presignedRequest = presigner.presignGetObject(presignRequest);
            return presignedRequest.url().toString();
        }
    }

    private File convertMultipartFileToFile(MultipartFile file){
        if(file.getOriginalFilename() == null)
            return null;
        File convertedFile = new File(file.getOriginalFilename());
        try{
            Files.copy(file.getInputStream(), convertedFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return convertedFile;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}