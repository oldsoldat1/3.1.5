package org.example.resttemplate;


import org.example.resttemplate.model.User;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class RestTemplateApplication {
    private static final String BASE_URL = "http://94.198.50.185:7081/api/users";

    public static void main(String[] args) {
        SpringApplication.run(RestTemplateApplication.class, args);

        RestTemplate restTemplate = new RestTemplate();
        String sessionId = null;
        StringBuilder resultCode = new StringBuilder();
        try {

            System.out.println("GET запрос");
            HttpHeaders getHeaders = new HttpHeaders();
            HttpEntity<String> getEntity = new HttpEntity<>(getHeaders);

            ResponseEntity<String> getResponse = restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.GET,
                    getEntity,
                    String.class
            );

            if (getResponse.getHeaders().containsHeader("Set-Cookie")) {
                sessionId = getResponse.getHeaders().getFirst("Set-Cookie").split(";")[0];
                System.out.println("sessionId: " + sessionId);
            } else {
                throw new RuntimeException("не удалось получить session ID");
            }

            System.out.println("POST запрос");
            User newUser = new User(3L, "James", "Brown", (byte) 40);

            HttpHeaders postHeaders = new HttpHeaders();
            postHeaders.add("Cookie", sessionId);
            postHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<User> postEntity = new HttpEntity<>(newUser, postHeaders);

            ResponseEntity<String> postResponse = restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    postEntity,
                    String.class
            );

            if (postResponse.getStatusCode() == HttpStatus.OK) {
                resultCode.append(postResponse.getBody());
                System.out.println("Часть кода " + postResponse.getBody());
            }

            System.out.println("PUT запрос");
            User userPut = new User(3L, "Tomas", "Shelby", (byte) 40);
            HttpHeaders putHeaders = new HttpHeaders();
            putHeaders.set("Cookie", sessionId);
            putHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<User> putEntity = new HttpEntity<>(userPut, putHeaders);

            ResponseEntity<String> putResponse = restTemplate.exchange(
                    BASE_URL,
                    HttpMethod.PUT,
                    putEntity,
                    String.class
            );
            if (putResponse.getStatusCode() == HttpStatus.OK) {
                resultCode.append(putResponse.getBody());
                System.out.println("Часть кода "+ putResponse.getBody());
            }

            System.out.println("DELETE запрос");
            HttpHeaders deleteHeaders = new HttpHeaders();
            deleteHeaders.set("Cookie", sessionId);
            HttpEntity<String> deleteEntity = new HttpEntity<>(deleteHeaders);

            ResponseEntity<String> deleteResponse = restTemplate.exchange(
                    BASE_URL + "/3",
                    HttpMethod.DELETE,
                    deleteEntity,
                    String.class
            );

            if (deleteResponse.getStatusCode() == HttpStatus.OK) {
                resultCode.append(deleteResponse.getBody());
                System.out.println("Часть кода " + deleteResponse.getBody());
            }
            System.out.println("Итоговый запрос " + resultCode.toString());
            System.out.println("Длина кода " + resultCode.length());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
