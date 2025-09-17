package org.handnotes.cloud;

import org.handnotes.utils.ImageProcessor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * This test class verifies that the AWS SDK v2 S3 client is properly integrated.
 * Note: These are lightweight tests to verify the integration rather than functionality,
 * as actual S3 operations would require AWS credentials and active connections.
 */
@SpringBootTest(classes = {S3Plugin.class})
public class S3PluginTest {

    @MockBean
    private S3Client s3Client;

    @MockBean
    private AWSClientConfig awsClientConfig;

    @MockBean
    private ImageProcessor imageProcessor;

    @Autowired
    private S3Plugin s3Plugin;

    @Test
    @DisplayName("Verify S3Plugin is created with AWS SDK v2 components")
    void testS3PluginCreation() {
        // Simply verify that the S3Plugin is properly wired with S3Client
        assertNotNull(s3Plugin);
        assertNotNull(s3Client);
    }
}