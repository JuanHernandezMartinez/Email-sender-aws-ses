package com.prueba.correo;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.*;

@Slf4j
@Controller
@RequestMapping("/")
public class CorreoController {
    @Value("${spring.cloud.aws.region.static}")
    String region;
    private final SesClient sesClient;

    public CorreoController(SesClient sesClient) {
        this.sesClient = sesClient;
    }

    @PostMapping
    public ResponseEntity<String> sendMail(@RequestBody() BodyRequest body){
        try{
            sendEmail(body.getTo(),"Hola", body.getMessage());
        } catch (Exception e) {
            log.info("Enviado mal: {}", e.getMessage());
            return ResponseEntity.status(500).body("Enviado mal");
        }
        log.info("Enviado bien");
        return ResponseEntity.ok().body("Enviado bien");
    }

    public void sendEmail(String to, String subject, String body) {

        SendEmailRequest request = SendEmailRequest.builder()
                .destination(Destination.builder()
                        .toAddresses(to)
                        .build())
                .message(Message.builder()
                        .subject(Content.builder()
                                .data(subject)
                                .build())
                        .body(Body.builder()
                                .html(Content.builder()
                                        .data(body)
                                        .build())
                                .build())
                        .build())
                .source("parral@diagnoconsmail.site")
                .build();

        sesClient.sendEmail(request);
    }
}
