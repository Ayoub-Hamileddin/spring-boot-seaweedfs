package com.ayoub.mini_seaweedfs.controller;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import org.springframework.http.HttpHeaders;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/fichiers")
public class FichierController {
    private final S3Client s3Client;
    private final String bucket;

    public FichierController(S3Client s3 , @Value("${s3.bucket}") String bucket){
        this.s3Client = s3;
        this.bucket = bucket;
        createBucket();
    }

    private void createBucket(){
        try {
            s3Client.headBucket(r -> r.bucket(bucket));
        }catch (NoSuchBucketException e){
            s3Client.createBucket(r ->r.bucket(bucket));
        }
    }

    @PostMapping("/envoyer")
    public String envoyer(@RequestParam MultipartFile file) throws IOException {
        String key = UUID.randomUUID() + "-" + file.getOriginalFilename();
        s3Client.putObject(r -> r.bucket(bucket).key(key).contentType(file.getContentType()), RequestBody.fromBytes(file.getBytes()));
        return key;
    }

    @GetMapping("/telecharger/{key}")
    public ResponseEntity<byte[]> telecharger(@PathVariable String key){
        var object = s3Client.getObjectAsBytes(r->r.bucket(bucket).key(key));

        String filename = key;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE,object.response().contentType())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(object.asByteArray());
    }
}
