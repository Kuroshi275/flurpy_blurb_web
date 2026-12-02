package com.flurpyblurb.web;

import com.flurpyblurb.config.AppProperties;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Дані, потрібні на кожній сторінці сайту (меню, кнопка "Грати"). */
@ControllerAdvice
public class GlobalModelAdvice {

    private final AppProperties properties;
    private final ObjectProvider<ClientRegistrationRepository> oauthClients;

    public GlobalModelAdvice(AppProperties properties, ObjectProvider<ClientRegistrationRepository> oauthClients) {
        this.properties = properties;
        this.oauthClients = oauthClients;
    }

    @ModelAttribute("playUrl")
    public String playUrl() {
        return properties.frontendUrl() + "/play";
    }

    @ModelAttribute("frontendUrl")
    public String frontendUrl() {
        return properties.frontendUrl();
    }

    @ModelAttribute("githubEnabled")
    public boolean githubEnabled() {
        return oauthClients.getIfAvailable() != null;
    }
}
