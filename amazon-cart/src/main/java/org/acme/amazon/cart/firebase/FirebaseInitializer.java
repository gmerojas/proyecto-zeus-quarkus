package org.acme.amazon.cart.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.io.InputStream;

@Singleton
public class FirebaseInitializer {

    @PostConstruct
    public void init() {
        System.out.println("DEBUG: 0");
        try (InputStream serviceAccount = getClass().getResourceAsStream("/firebase/flutter-bloc-one-serviceAccountKey.json")) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            System.out.println("DEBUG: 1");
            if (FirebaseApp.getApps().isEmpty()) {
                System.out.println("DEBUG: 2");
                FirebaseApp.initializeApp(options);
            }
            System.out.println("DEBUG: 3");
        } catch (IOException e) {
            System.out.println("DEBUG: E1");
            throw new RuntimeException("Error al inicializar Firebase", e);
        }
    }
}